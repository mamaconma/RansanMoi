from pathlib import Path

p = Path("LocalUIV16.inc")
s = p.read_text(encoding="utf-8")
old_resolve = "options:NSURLBookmarkResolutionWithSecurityScope"
old_create = "NSData *mark=[u bookmarkDataWithOptions:NSURLBookmarkCreationWithSecurityScope includingResourceValuesForKeys:nil relativeToURL:nil error:NULL];"
new_create = """BOOL bookmarkScoped=[u startAccessingSecurityScopedResource];
        NSData *mark=[u bookmarkDataWithOptions:0 includingResourceValuesForKeys:nil relativeToURL:nil error:NULL];
        if(bookmarkScoped)[u stopAccessingSecurityScopedResource];"""
if old_resolve not in s or old_create not in s:
    if "NSURLBookmarkResolutionWithSecurityScope" in s or "NSURLBookmarkCreationWithSecurityScope" in s:
        raise SystemExit("Unexpected bookmark code; inspect LocalUIV16.inc")
    print("iOS bookmark patch already applied")
else:
    s = s.replace(old_resolve, "options:0", 1).replace(old_create, new_create, 1)
    p.write_text(s, encoding="utf-8")
    print("Patched iOS bookmark creation and resolution; retained scoped file access")
