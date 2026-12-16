#!/usr/bin/env python3
"""
Parses Firebase Test Lab JUnit XML outputs, device logs, and screenshots to
produce:
1. A Markdown summary (`summary.md`) suitable for GitHub Actions Job Summaries.
2. A self-contained HTML test summary report (`test-summary.html`).

Uses only Python standard library modules for zero-dependency execution on CI.
"""

from __future__ import annotations

import argparse
import html
import re
import xml.etree.ElementTree as ET
from dataclasses import dataclass, field
from datetime import datetime, timezone
from pathlib import Path
from typing import Iterable


@dataclass
class TestCaseResult:
    device_label: str
    classname: str
    name: str
    duration_sec: float
    status: str  # PASSED | FAILED | SKIPPED
    failure_message: str = ""
    stack_trace: str = ""


@dataclass
class ReportSummary:
    results_dir: Path
    devices: set[str] = field(default_factory=set)
    cases: list[TestCaseResult] = field(default_factory=list)
    screenshots: list[Path] = field(default_factory=list)
    log_files: list[Path] = field(default_factory=list)
    xml_files: list[Path] = field(default_factory=list)

    @property
    def total(self) -> int:
        return len(self.cases)

    @property
    def passed(self) -> int:
        return sum(1 for c in self.cases if c.status == "PASSED")

    @property
    def failed(self) -> int:
        return sum(1 for c in self.cases if c.status == "FAILED")

    @property
    def skipped(self) -> int:
        return sum(1 for c in self.cases if c.status == "SKIPPED")

    @property
    def total_duration(self) -> float:
        return sum(c.duration_sec for c in self.cases)


DEVICE_DIR_PATTERN = re.compile(r"([A-Za-z0-9._-]+)-(\d+)-([a-zA-Z_]+)-(portrait|landscape)")


def infer_device_label(xml_path: Path, root_dir: Path) -> str:
    """Extracts device model and Android API level from FTL result path."""
    rel_parts = xml_path.relative_to(root_dir).parts
    for part in rel_parts:
        match = DEVICE_DIR_PATTERN.search(part)
        if match:
            model, api_level, locale, orientation = match.groups()
            return f"{model} (Android API {api_level}, {locale}, {orientation})"
    return "Cloud Virtual Device"


def iter_testsuites(xml_root: ET.Element) -> Iterable[ET.Element]:
    if xml_root.tag == "testsuite":
        yield xml_root
    elif xml_root.tag == "testsuites":
        for suite in xml_root.findall("testsuite"):
            yield suite


def parse_results(results_dir: Path) -> ReportSummary:
    summary = ReportSummary(results_dir=results_dir)
    if not results_dir.exists():
        return summary

    summary.xml_files = sorted(results_dir.rglob("*.xml"))
    summary.screenshots = sorted(results_dir.rglob("*.png"))
    summary.log_files = sorted(
        p for p in results_dir.rglob("*")
        if p.is_file() and (p.name == "logcat" or p.suffix == ".log")
    )

    for xml_file in summary.xml_files:
        try:
            tree = ET.parse(xml_file)
        except ET.ParseError:
            continue

        root = tree.getroot()
        suites = list(iter_testsuites(root))
        if not suites:
            continue

        device_label = infer_device_label(xml_file, results_dir)
        summary.devices.add(device_label)

        for suite in suites:
            for case in suite.findall("testcase"):
                classname = case.attrib.get("classname", "UnknownClass")
                name = case.attrib.get("name", "unknownTest")
                try:
                    duration = float(case.attrib.get("time", "0") or 0.0)
                except ValueError:
                    duration = 0.0

                failure = case.find("failure")
                error = case.find("error")
                skipped = case.find("skipped")

                if failure is not None or error is not None:
                    node = failure if failure is not None else error
                    status = "FAILED"
                    msg = (node.attrib.get("message") or "").strip() if node is not None else ""
                    trace = (node.text or "").strip() if node is not None else ""
                    if not msg and trace:
                        msg = trace.splitlines()[0]
                elif skipped is not None:
                    status = "SKIPPED"
                    msg = (skipped.attrib.get("message") or "Skipped").strip()
                    trace = ""
                else:
                    status = "PASSED"
                    msg = ""
                    trace = ""

                summary.cases.append(
                    TestCaseResult(
                        device_label=device_label,
                        classname=classname,
                        name=name,
                        duration_sec=duration,
                        status=status,
                        failure_message=msg,
                        stack_trace=trace,
                    )
                )

    return summary


def render_markdown(summary: ReportSummary) -> str:
    generated_at = datetime.now(timezone.utc).strftime("%Y-%m-%d %H:%M:%S UTC")
    devices_str = ", ".join(sorted(summary.devices)) if summary.devices else "No device XML parsed"
    overall_status = "PASSED" if summary.failed == 0 and summary.total > 0 else (
        "FAILED" if summary.failed > 0 else "NO_RESULTS"
    )

    lines = [
        "## Firebase Test Lab Execution Summary",
        "",
        f"- **Status:** `{overall_status}`",
        f"- **Generated:** {generated_at}",
        f"- **Devices:** {devices_str}",
        f"- **Total:** {summary.total} | **Passed:** {summary.passed} | "
        f"**Failed:** {summary.failed} | **Skipped:** {summary.skipped}",
        f"- **Total Test Duration:** {summary.total_duration:.2f}s",
        f"- **Artifacts Collected:** {len(summary.xml_files)} XML report(s), "
        f"{len(summary.log_files)} log file(s), {len(summary.screenshots)} screenshot(s)",
        "",
    ]

    if summary.cases:
        lines.extend([
            "### Test Case Results",
            "",
            "| Status | Test Suite | Test Method | Duration (s) | Device |",
            "|---|---|---|---|---|",
        ])
        for case in summary.cases:
            short_cls = case.classname.split(".")[-1]
            badge = {"PASSED": "PASS", "FAILED": "FAIL", "SKIPPED": "SKIP"}[case.status]
            lines.append(
                f"| `{badge}` | `{short_cls}` | `{case.name}` | "
                f"{case.duration_sec:.2f} | {case.device_label} |"
            )
        lines.append("")

    failed_cases = [c for c in summary.cases if c.status == "FAILED"]
    if failed_cases:
        lines.extend(["### Failure Details", ""])
        for case in failed_cases:
            lines.append(f"#### `{case.classname}#{case.name}` ({case.device_label})")
            if case.failure_message:
                lines.append(f"- **Message:** `{case.failure_message}`")
            if case.stack_trace:
                excerpt = "\n".join(case.stack_trace.splitlines()[:12])
                lines.extend(["```text", excerpt, "```"])
            lines.append("")

    return "\n".join(lines)


def render_html(summary: ReportSummary) -> str:
    generated_at = datetime.now(timezone.utc).strftime("%Y-%m-%d %H:%M:%S UTC")
    devices_str = ", ".join(sorted(summary.devices)) if summary.devices else "Not detected"

    rows_html = []
    for case in summary.cases:
        short_cls = html.escape(case.classname.split(".")[-1])
        method = html.escape(case.name)
        device = html.escape(case.device_label)
        badge_cls = case.status.lower()
        details = html.escape(case.failure_message or "-")
        rows_html.append(
            f"<tr>"
            f"<td><span class='badge {badge_cls}'>{case.status}</span></td>"
            f"<td>{short_cls}</td>"
            f"<td><code>{method}</code></td>"
            f"<td>{case.duration_sec:.2f}s</td>"
            f"<td>{device}</td>"
            f"<td>{details}</td>"
            f"</tr>"
        )

    screenshots_html = "".join(
        f"<li><code>{html.escape(str(p.relative_to(summary.results_dir)))}</code></li>"
        for p in summary.screenshots
    ) or "<li>None captured (screenshots are captured on failures).</li>"

    logs_html = "".join(
        f"<li><code>{html.escape(str(p.relative_to(summary.results_dir)))}</code></li>"
        for p in summary.log_files
    ) or "<li>No log files discovered.</li>"

    table_body_html = (
        "".join(rows_html)
        if rows_html
        else "<tr><td colspan='6'>No JUnit XML test cases found.</td></tr>"
    )

    return f"""<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <title>Mobile QA Automation - Firebase Test Lab Summary</title>
  <style>
    body {{ font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; margin: 32px; background: #f8fafc; color: #0f172a; }}
    h1, h2 {{ color: #1e3a8a; }}
    .meta {{ color: #475569; margin-bottom: 20px; }}
    .cards {{ display: flex; gap: 16px; flex-wrap: wrap; margin-bottom: 24px; }}
    .card {{ background: #fff; border: 1px solid #e2e8f0; border-radius: 8px; padding: 16px 24px; min-width: 130px; }}
    .card .num {{ font-size: 28px; font-weight: 700; }}
    .passed {{ color: #15803d; }}
    .failed {{ color: #dc2626; }}
    .skipped {{ color: #b45309; }}
    table {{ width: 100%; border-collapse: collapse; background: #fff; border: 1px solid #e2e8f0; }}
    th, td {{ padding: 10px 12px; border-bottom: 1px solid #e2e8f0; text-align: left; font-size: 14px; }}
    th {{ background: #f1f5f9; }}
    .badge {{ padding: 3px 8px; border-radius: 4px; font-weight: 600; font-size: 12px; color: #fff; }}
    .badge.passed {{ background: #15803d; color: #fff; }}
    .badge.failed {{ background: #dc2626; color: #fff; }}
    .badge.skipped {{ background: #b45309; color: #fff; }}
  </style>
</head>
<body>
  <h1>Cloud Mobile QA Automation Report</h1>
  <p class="meta">Generated: {html.escape(generated_at)} | Devices: {html.escape(devices_str)}</p>

  <div class="cards">
    <div class="card"><div>Total Tests</div><div class="num">{summary.total}</div></div>
    <div class="card"><div>Passed</div><div class="num passed">{summary.passed}</div></div>
    <div class="card"><div>Failed</div><div class="num failed">{summary.failed}</div></div>
    <div class="card"><div>Skipped</div><div class="num skipped">{summary.skipped}</div></div>
    <div class="card"><div>Duration</div><div class="num">{summary.total_duration:.2f}s</div></div>
  </div>

  <h2>Test Execution Matrix</h2>
  <table>
    <thead>
      <tr>
        <th>Status</th>
        <th>Test Suite</th>
        <th>Test Method</th>
        <th>Duration</th>
        <th>Device / OS</th>
        <th>Details</th>
      </tr>
    </thead>
    <tbody>
      {table_body_html}
    </tbody>
  </table>

  <h2>Captured Logs</h2>
  <ul>{logs_html}</ul>

  <h2>Captured Screenshots</h2>
  <ul>{screenshots_html}</ul>
</body>
</html>
"""


def main() -> None:
    parser = argparse.ArgumentParser(description="Generate Markdown and HTML reports from FTL results.")
    parser.add_argument("--results-dir", type=Path, default=Path("ftl-results"))
    args = parser.parse_args()

    args.results_dir.mkdir(parents=True, exist_ok=True)
    summary = parse_results(args.results_dir)

    md_path = args.results_dir / "summary.md"
    html_path = args.results_dir / "test-summary.html"

    md_path.write_text(render_markdown(summary), encoding="utf-8")
    html_path.write_text(render_html(summary), encoding="utf-8")
    print(f"Generated reports: {md_path} and {html_path}")


if __name__ == "__main__":
    main()
