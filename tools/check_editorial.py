#!/usr/bin/env python3
"""Protect the flat-background Cartoteka and original 3D carousel."""
from pathlib import Path
from zipfile import ZipFile
import re

ROOT = Path(__file__).resolve().parents[1]
read = lambda rel: (ROOT / rel).read_text(encoding="utf-8")
path = "native-source/app/velora/reader/crtui/"
home = read(path + "NoirHomeView.java")
deck = read(path + "NoirCoverDeck.java")
shelf = read(path + "NoirShelfGeometry.java")
ticket = read(path + "NoirBookTicket.java")
settings = read(path + "ThemeSettingsActivity.java")
themes = read(path + "AppTheme.java")
routing = read(path + "HomePresentation.java")
style = read(path + "NoirHomeStyle.java")
fonts = read(path + "NoirUi.java")
manifest = read("decoded/apktool.yml")

checks = {
    "Cartoteka keeps its original 3D cover deck":
        "deck = new NoirCoverDeck(" in home and "drawSpine(canvas, card" in deck,
    "original perspective rendering stays intact":
        "float yaw =" in shelf and "shelf.intersectsViewport(offset)" in deck,
    "swipe gestures and settle animation remain":
        "onTouchEvent(MotionEvent" in deck and "settle(" in deck,
    "Cartoteka vector icons differ from pixel-cat without affecting it":
        "if(!AppTheme.isPixel()){smooth(p,rows);return;}" in
           read(path + "PixelIconPaths.java")
        and "private static void smooth(PathBuilder p,int[] rows)" in
           read(path + "PixelIconPaths.java")
        and "changedVectorStyle" in read(path + "AppTheme.java"),
    "Cartoteka shelves draw rounded frames and outline icons":
        "if(AppTheme.isNoir())" in read(path + "ReadingShelvesView.java")
        and "c.drawRoundRect(rounded,dp(8),dp(8),p);" in
            read(path + "ReadingShelvesView.java"),
    "Cartoteka compact navigation and long-press actions":
        "toolbar.setMinimumHeight(dp(52));" in home
        and "tab.setMinHeight(dp(VeloraDesign.TOUCH_TARGET_DP));" in home
        and "deck.setOnLongClickListener" in home
        and "performLongClick()" in deck,
    "Cartoteka archival reading progress and catalog number":
        'volume.setText(String.format(java.util.Locale.US, "№ %03d / %03d"' in ticket
        and "progressRule.setProgress(fraction);" in ticket,
    "Cartoteka catalog and drawer share the selected paper":
        "panel.setBackgroundDrawable(new NoirHomeWallpaper(context,panel));" in read(path + "NoirCatalogSheet.java")
        and "scroll.setBackgroundDrawable(new NoirHomeWallpaper(c, scroll));" in home,
    "Cartoteka-only selected wallpaper on shelves, metadata and statistics":
        "if(AppTheme.isNoir())setBackgroundDrawable(new NoirHomeWallpaper(getContext(),this))" in
            read(path + "MinimalStatsView.java")
        and "if(AppTheme.isNoir())setBackgroundDrawable(new NoirHomeWallpaper(getContext(),this))" in
            read(path + "MetadataEditorView.java")
        and "if(AppTheme.isNoir())setBackgroundDrawable(new NoirHomeWallpaper(getContext(),this))" in
            read(path + "ReadingShelvesView.java"),
    "Cartoteka-only dot paper in the notes editor":
        'colors.put("archive",AppTheme.isNoir());' in read(path + "RichNoteEditorActivity.java")
        and "classList.toggle('archive-theme',!!colors.archive)" in
            read("decoded/assets/velora-rich-notes/editor.html"),
    "Other themes retain their own theme-settings wallpaper":
        "if(AppTheme.isNoir())scroll.setBackgroundDrawable(new NoirHomeWallpaper(this,scroll));"
        in read(path + "ThemeSettingsActivity.java"),
    "Cartoteka keeps library visible without scrolling":
        "addView(library, librarySize);" in home
        and "page.addView(library, librarySize);" not in home
        and "fitDeckToViewport(w, h);" in home
        and "height - reserved" in home,
    "Reading page never inherits Cartoteka dots in top and bottom gutters":
        "!AppTheme.isNoir() || ReaderStatus.isReader(activity)" in
           read(path + "NoirDotPaper.java")
        and "AppTheme.isNoir() && !ReaderStatus.isReader(activity)" in
           read(path + "CrtScreenLayout.java")
        and "AppTheme.isNoir() && !ReaderStatus.isReader(getContext())" in
           read(path + "CrtScreenLayout.java")
        and "activity.getWindow().setBackgroundDrawable(new ColorDrawable(paper));" in
           read(path + "CrtScreenLayout.java")
        and "updatePaperBackground();" in read(path + "CrtScreenLayout.java"),
    "Cartoteka paper reaches CRT host and Android system-bar insets":
        "content.setBackgroundDrawable(new NoirHomeWallpaper(activity, content))" in
            read(path + "NoirDotPaper.java")
        and "screen.setBackgroundDrawable(new NoirHomeWallpaper(activity, screen));" in
            read(path + "CrtScreenLayout.java")
        and "const/4 v5, 0x1" in
            read("decoded/smali_classes6/app/velora/reader/CrtUi.smali"),
    "full-width 3D shelf and original narrow editorial ticket":
        "contentSize.width = w;" in home
        and "contentSize.leftMargin = -margin;" in home
        and "ticket.setLayoutParams(new LayoutParams(Math.min(space, dp(420)), -2));" in home,
    "book visibility uses physical screen edges rather than an arbitrary index":
        "shelf.intersectsViewport(offset)" in deck
        and "MAX_WINDOW_DISTANCE" not in deck
        and "if (!shelf.intersectsViewport(i - position)) break;" in deck
        and "VISIBLE_DISTANCE" not in shelf,
    "unclamped multi-book touch interaction":
        "float delta = -dx / shelf.gestureStride();" in deck,
    "halo has a smooth elliptical zero-alpha feather":
        "smoothstep(.73f, 1f, distance)" in read(path + "NoirShelfGlow.java")
        and "SPREAD_Y = .23f" in read(path + "NoirShelfGlow.java"),
    "original centered-cover layout stays":
        "centeredCoverTop()" in home and "centeredTop" in home,
    "Cartoteka masthead and filter controls stay":
        'NoirUi.text(c, "VELORA"' in home and 'NoirUi.text(c, "Картотека"' in home
        and 'String[] labels = {"Все", "Читаю", "Прочитано"}' in home
        and "active ? VeloraDesign.EDITORIAL_GOLD" in home,
    "reading and book-journal actions remain":
        'read = action(c, "Читать"' in ticket and 'diary = action(c, "Дневник"' in ticket,
    "cover-matched three-band glow stays behind selected 3D book":
        "NoirShelfGlow.accent(value," in deck
        and "drawGlow(canvas, left" in deck
        and "new NoirShelfGlow()" in deck
        and "glow.fadeAtEdges(canvas" not in deck
        and "outer + middle + inner" in read(path + "NoirShelfGlow.java"),
    "diary uses the same dot-grid drawable as Cartoteka":
        "backdrop.setBackgroundDrawable(new NoirDotPaper(this, backdrop));" in
          read(path + "NoirSpreadActivity.java"),
    "all Cartoteka screens use the common dot wallpaper":
        "new NoirHomeWallpaper(c, scroll)" in home
        and "new NoirDotPaper(context,owner)" in read(path + "NoirHomeWallpaper.java")
        and "paperSettings()" not in home,
    "window wallpaper is accessible to the cross-package smali caller":
        "public final class NoirDotPaper extends Drawable" in read(path + "NoirDotPaper.java")
        and "public static void applyWindow(Activity activity)" in read(path + "NoirDotPaper.java"),
    "dot grid extends beneath both transparent system bars":
        "NoirDotPaper;->applyWindow" in read("decoded/smali_classes6/app/velora/reader/CrtUi.smali")
        and "return 0L;" in read(path + "HomePresentation.java")
        and "phase.setTranslate(-screen[0], -screen[1])" in read(path + "NoirDotPaper.java"),
    "realistic curl shading preserved on reader paper":
        "new int[]{0x44000000,0x25000000" in read(path + "PageCurlView.java")
        and "paperTone(.82f)" in read(path + "PageCurlView.java"),
    "retired newspaper controls do not override dotted Cartoteka":
        "this::paperSettings" not in home
        and "NoirNewspaperPaper" not in settings
        and "new NoirNewspaperPaper" not in read(path + "NoirHomeWallpaper.java"),
    "experimental gallery removed from theme menu and router":
        "archive_gallery_lab" not in themes and "ARCHIVE_GALLERY" not in routing
        and "Архивная галерея" not in settings,
    "Cartoteka shares the cream paper and blue ink with the main theme":
        "NoirDotPaper.PAPER" in style and "VeloraDesign.EDITORIAL_ACCENT" in style
        and "VeloraDesign.EDITORIAL_PAPER" in read(path + "NoirDotPaper.java")
        and "new BookplateView(c)" in home,
    "no old unlicensed Schueler font required":
        "schuelerBold" not in fonts,
    "EPUB footnotes do not navigate away for marked notes":
        "FootnoteContent;->likelyFootnote" in
            read("decoded/smali_classes20/org/readium/r2/navigator/R2BasicWebView$VeloraNoteTask.smali")
        and "note_ready" in
            read("decoded/smali_classes20/org/readium/r2/navigator/R2BasicWebView$VeloraNoteTask.smali"),
    "Footnote popup follows tap location and Cartoteka reading paper":
        "float tapX=Float.NaN,tapY=frame.centerY();" in read(path + "FootnotePopup.java")
        and "final int background=archive?paper:" in read(path + "FootnotePopup.java")
        and 'if(archive)body.setTypeface(Typeface.create("serif",Typeface.NORMAL));' in
            read(path + "FootnotePopup.java"),
    "APK version follows the app's 0.9.x versioning":
        (version := re.search(r"versionCode:\s*(\d+)\s+versionName:\s*0\.9\.(\d+)", manifest))
        and int(version[1]) == 100 + int(version[2]),
}
apk = ROOT / "build-output/Velora-CRT.apk"
if apk.is_file():
    with ZipFile(apk) as archive:
        names = archive.namelist()
        checks["APK contains original pixel skin font"] = "assets/fonts/VeloraPixel.ttf" in names
        checks["APK contains no Schueler font"] = not any("SchuelerSuperHyperXPPlus" in name for name in names)
for label, passed in checks.items():
    print(("PASS" if passed else "FAIL") + ": " + label)
if not all(checks.values()):
    raise SystemExit(1)
