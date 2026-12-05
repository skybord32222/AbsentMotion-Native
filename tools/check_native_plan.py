from pathlib import Path
import re
import subprocess
import sys
from urllib.parse import unquote, urlsplit


ROOT = Path(__file__).resolve().parents[1]
LINK = re.compile(r"(?<!!)\[[^\]\n]*\]\(([^)\n]+)\)")
STATUS = {"ready", "in-progress", "blocked", "planned", "done", "paused"}


def slug(heading):
    return re.sub(r"\s+", "-", re.sub(r"[^\w\s-]", "", heading.lower().strip()))


def main():
    tracked = set(subprocess.check_output(["git", "ls-files", "-z"], cwd=ROOT).decode().split("\0"))
    documents = [ROOT / "PLAN.md", ROOT / "AGENTS.md"] + sorted((ROOT / "docs/native").rglob("*.md"))
    errors = []
    links = 0
    for document in documents:
        relative = document.relative_to(ROOT).as_posix()
        if not document.is_file() or not document.resolve().is_relative_to(ROOT):
            errors.append(relative + ": missing or external planning document")
            continue
        text = document.read_text(encoding="utf-8")
        if re.search(r"https?://github\.com/[^\s)]+/(?:issues|pull)/", text):
            errors.append(relative + ": use Markdown work specifications, not issue/PR coordination links")
        if re.search(r"(?<![\w./])/(?:home|Users)/|[A-Za-z]:\\|research/(?:artifacts|derived)/", text):
            errors.append(relative + ": private host/research path in planning")
        for raw in LINK.findall(text):
            links += 1
            target = raw.strip().strip("<>")
            parsed = urlsplit(target)
            if parsed.scheme in {"https", "http", "mailto"}:
                continue
            if parsed.scheme or parsed.netloc:
                errors.append(relative + ": unsupported link scheme")
                continue
            destination = (document.parent / unquote(parsed.path)).resolve() if parsed.path else document.resolve()
            if not destination.is_relative_to(ROOT):
                errors.append(relative + ": local link leaves repository")
                continue
            path = destination.relative_to(ROOT).as_posix()
            exists = destination.exists() or path in tracked or any(item.startswith(path.rstrip("/") + "/") for item in tracked)
            if not exists:
                errors.append(relative + ": missing target " + path)
                continue
            if parsed.fragment and destination.suffix == ".md":
                if destination.is_file():
                    content = destination.read_text(encoding="utf-8")
                else:
                    content = subprocess.check_output(["git", "show", "HEAD:" + path], cwd=ROOT).decode()
                headings = [slug(value) for value in re.findall(r"^#{1,6}\s+(.+?)\s*$", content, re.MULTILINE)]
                if unquote(parsed.fragment) not in headings:
                    errors.append(relative + ": missing heading " + path + "#" + parsed.fragment)
    index = (ROOT / "PLAN.md").read_text(encoding="utf-8")
    rows = re.findall(r"^\|\s*([A-Z]\d+)\s*\|\s*([^|]+?)\s*\|(.+)$", index, re.MULTILINE)
    ids = [row[0] for row in rows]
    if not rows or len(ids) != len(set(ids)):
        errors.append("PLAN.md: missing work rows or duplicate work IDs")
    for identity, status, detail in rows:
        if status not in STATUS or not LINK.search(detail):
            errors.append("PLAN.md: invalid status or missing detailed document for " + identity)
    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1
    print(f"PASS: {len(documents)} indexed planning documents, {links} links, {len(rows)} work rows; no URLs fetched")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
