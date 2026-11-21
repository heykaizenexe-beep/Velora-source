package app.velora.reader.crtui;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ScrollView;
import android.widget.TextView;
import app.velora.reader.core.model.Book;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import kotlin.jvm.functions.Function0;

/** Velora's bookshelf and reading card inside the existing Compose bottom navigation. */
final class EditorialHomeView extends LinearLayout {
    private static final int MATCH = LayoutParams.MATCH_PARENT;
    private static final int WRAP = LayoutParams.WRAP_CONTENT;

    private final ScrollView scroll;
    private final LinearLayout page, shelves, reading;
    private final TextView shelfCount;
    private final ImageButton menu;
    private final SharedPreferences state;
    private final EditorialSwipeDeck deck;
    private final TextView bookName, bookAuthor, progressLabel, read, resume;
    private HomeBinding home;
    private String fingerprint;
    private List<Book> items = new ArrayList<>();
    private int shelfWidth;
    private long selectedId;

    EditorialHomeView(Context context) {
        super(context);
        setOrientation(VERTICAL);
        setBackgroundColor(VeloraDesign.EDITORIAL_PAPER);
        state = context.getSharedPreferences("velora_editorial_home", Context.MODE_PRIVATE);
        selectedId = state.getLong("selected_book_id", -1L);
        scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        page = NoirUi.column(context);
        scroll.addView(page, new ScrollView.LayoutParams(MATCH, WRAP));
        addView(scroll, new LayoutParams(MATCH, MATCH));

        LinearLayout masthead = row();
        masthead.setMinimumHeight(dp(60));
        TextView name = NoirUi.text(context, "VELORA", 19, NoirHomeStyle.INK, NoirUi.SERIF);
        NoirUi.tracking(name, .18f);
        masthead.addView(name, new LayoutParams(0, WRAP, 1f));
        ImageButton add = NoirHomeStyle.icon(context, NoirHomeStyle.Symbol.ADD,
                "Добавить книгу", () -> action(home == null ? null : home.add));
        masthead.addView(add, new LayoutParams(dp(48), dp(48)));
        menu = NoirHomeStyle.icon(context, NoirHomeStyle.Symbol.MENU,
                "Открыть меню Velora", this::showMainMenu);
        LayoutParams menuSize = new LayoutParams(dp(48), dp(48));
        menuSize.leftMargin = dp(6);
        masthead.addView(menu, menuSize);
        page.addView(masthead, new LayoutParams(MATCH, WRAP));
        page.addView(NoirHomeStyle.rule(context), new LayoutParams(MATCH, dp(1)));

        LinearLayout header = row();
        header.setPadding(dp(2), dp(9), 0, dp(9));
        LinearLayout words = NoirUi.column(context);
        words.setGravity(Gravity.CENTER_VERTICAL);
        View accent = new View(context);
        accent.setBackgroundColor(VeloraDesign.EDITORIAL_GOLD);
        words.addView(accent, new LayoutParams(dp(30), dp(3)));
        words.addView(NoirUi.text(context, "Книжные полки", 32, NoirHomeStyle.INK, NoirUi.SERIF),
                new LayoutParams(MATCH, WRAP));
        shelfCount = NoirUi.text(context, "", 13, NoirHomeStyle.INK_MUTED, NoirUi.SANS);
        words.addView(shelfCount, new LayoutParams(MATCH, WRAP));
        header.addView(words, new LayoutParams(0, WRAP, 1f));
        header.addView(new BookplateView(context), new LayoutParams(dp(96), dp(100)));
        page.addView(header, new LayoutParams(MATCH, WRAP));

        shelves = NoirUi.column(context);
        shelves.setBackgroundDrawable(NoirHomeStyle.panel(context, NoirHomeStyle.SURFACE, NoirHomeStyle.EDGE, 2));
        shelves.setPadding(dp(1), dp(1), dp(1), dp(1));
        page.addView(shelves, new LayoutParams(MATCH, WRAP));
        TextView all = link("Вся библиотека  ›", () -> action(home == null ? null : home.library));
        all.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        page.addView(all, new LayoutParams(MATCH, WRAP));

        reading = NoirUi.column(context);
        reading.setVisibility(GONE);
        reading.setBackgroundDrawable(NoirHomeStyle.panel(context, NoirHomeStyle.SURFACE, NoirHomeStyle.EDGE, 2));
        reading.setPadding(dp(1), dp(1), dp(1), dp(1));
        page.addView(reading, new LayoutParams(MATCH, WRAP));
        deck = new EditorialSwipeDeck(context, new EditorialSwipeDeck.Listener() {
            @Override public void selected(Book book, int index, int total) { showBook(book, index, total); }
            @Override public void open(Book book) { if (home != null) home.openShownBook(book); }
            @Override public void actions(Book book) { if (home != null) home.showActionsFor(book); }
        });
        deck.setId(0x00c7a290);
        reading.addView(deck, new LayoutParams(MATCH, WRAP));
        reading.addView(NoirHomeStyle.rule(context), new LayoutParams(MATCH, dp(1)));

        LinearLayout metadata = NoirUi.column(context);
        metadata.setPadding(dp(15), dp(11), dp(15), dp(5));
        bookName = bookText(context, 24, NoirHomeStyle.INK, NoirUi.SERIF);
        bookAuthor = bookText(context, 14, NoirHomeStyle.INK_MUTED, NoirUi.SANS);
        progressLabel = NoirUi.text(context, "", 12, NoirHomeStyle.ACCENT, NoirUi.MEDIUM);
        progressLabel.setPadding(0, dp(5), 0, dp(5));
        metadata.addView(bookName, new LayoutParams(MATCH, WRAP));
        metadata.addView(bookAuthor, new LayoutParams(MATCH, WRAP));
        metadata.addView(progressLabel, new LayoutParams(MATCH, WRAP));
        read = link("Открыть книгу  ›", () -> {
            Book book = deck.selected();
            if (home != null && book != null) home.openShownBook(book);
        });
        read.setTextColor(Color.WHITE);
        read.setBackgroundDrawable(NoirHomeStyle.control(context, NoirHomeStyle.ACCENT, NoirHomeStyle.ACCENT_DARK, 0, 3));
        metadata.addView(read, new LayoutParams(MATCH, WRAP));
        resume = link("Вернуться к текущей книге  ›", () -> {
            if (home != null && home.current != null) home.openShownBook(home.current);
        });
        metadata.addView(resume, new LayoutParams(MATCH, WRAP));
        reading.addView(metadata, new LayoutParams(MATCH, WRAP));
    }

    void bind(List<Book> books, HomeBinding binding) {
        if (binding == null) return;
        home = binding;
        String updated = fingerprint(binding, books);
        if (updated.equals(fingerprint)) return;
        fingerprint = updated;

        List<Book> collection = new ArrayList<>();
        HashSet<Long> used = new HashSet<>();
        if (home.current != null && used.add(home.current.getId())) collection.add(home.current);
        appendBooks(collection, used, home.recent);
        appendBooks(collection, used, books);
        items = collection;

        shelfCount.setText(NoirCatalogSheet.bookCount(Math.max(home.librarySize, items.size())));
        reading.setVisibility(items.isEmpty() ? GONE : VISIBLE);
        deck.bind(items, selectedId);
        updateShelves();
    }

    private static void appendBooks(List<Book> collection, HashSet<Long> used, List<Book> incoming) {
        if (incoming == null) return;
        for (Book book : incoming) {
            if (book != null && used.add(book.getId())) collection.add(book);
        }
    }

    private static String fingerprint(HomeBinding binding, List<Book> books) {
        StringBuilder signature = new StringBuilder(binding.contentKey());
        if (books == null) return signature.toString();
        for (Book book : books) {
            if (book != null) {
                signature.append('|').append(book.getId()).append('~').append(book.getTitle())
                        .append('~').append(book.getAuthor()).append('~').append(book.getDisplayCoverPath())
                        .append('~').append(Float.floatToIntBits(book.getProgress()));
            }
        }
        return signature.toString();
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        int inset = Math.max(dp(14), (width - dp(620)) / 2);
        if (page.getPaddingLeft() != inset) page.setPadding(inset, dp(3), inset, dp(20));
        int usable = Math.max(0, width - 2 * inset - dp(2));
        if (shelfWidth != usable) {
            shelfWidth = usable;
            updateShelves();
        }
        super.onMeasure(widthSpec, heightSpec);
    }

    private void updateShelves() {
        shelves.removeAllViews();
        Context context = getContext();
        if (items.isEmpty()) {
            LinearLayout empty = NoirUi.column(context);
            empty.setGravity(Gravity.CENTER_HORIZONTAL);
            empty.setPadding(dp(15), dp(21), dp(15), dp(15));
            TextView caption = NoirUi.text(context, "На полках пока пусто", 22, NoirHomeStyle.INK, NoirUi.SERIF);
            caption.setGravity(Gravity.CENTER);
            empty.addView(caption, new LayoutParams(MATCH, WRAP));
            empty.addView(link("Добавить первую книгу  +", () -> action(home == null ? null : home.add)),
                    new LayoutParams(MATCH, WRAP));
            shelves.addView(empty, new LayoutParams(MATCH, WRAP));
            return;
        }

        int columns = Math.min(5, Math.max(2, shelfWidth / dp(96)));
        int visible = Math.min(items.size(), columns * 2);
        for (int start = 0; start < visible; start += columns) {
            LinearLayout shelf = row();
            shelf.setGravity(Gravity.BOTTOM);
            shelf.setPadding(dp(5), dp(12), dp(5), dp(6));
            for (int column = 0; column < columns; column++) {
                int index = start + column;
                shelf.addView(index < visible ? shelfBook(items.get(index)) : new View(context),
                        new LayoutParams(0, WRAP, 1f));
            }
            if (start > 0) shelves.addView(NoirHomeStyle.rule(context), new LayoutParams(MATCH, dp(1)));
            shelves.addView(shelf, new LayoutParams(MATCH, WRAP));
        }
    }

    private View shelfBook(Book book) {
        Context context = getContext();
        FrameLayout tile = new FrameLayout(context);
        tile.setPadding(dp(5), dp(2), dp(5), dp(2));
        tile.setBackgroundDrawable(NoirHomeStyle.control(context, Color.TRANSPARENT, NoirHomeStyle.HIGHLIGHT, 0, 2));
        ShelfCoverView cover = new ShelfCoverView(context, book);
        cover.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        tile.addView(cover, new FrameLayout.LayoutParams(MATCH, WRAP));
        VeloraDesign.touchTarget(tile);
        tile.setContentDescription("Открыть " + title(book));
        tile.setOnClickListener(view -> home.openShownBook(book));
        tile.setOnLongClickListener(view -> home.showActionsFor(book));
        return tile;
    }

    private void showBook(Book book, int index, int total) {
        if (book == null) return;
        bookName.setText(title(book));
        bookAuthor.setText(TextUtils.isEmpty(book.getAuthor()) ? "Неизвестный автор" : book.getAuthor());
        int percent = Math.round(LayoutSpec.progress(book.getProgress()) * 100f);
        progressLabel.setText(percent + "% прочитано" + (total > 1 ? "  •  " + (index + 1) + " / " + total : ""));
        read.setText(percent > 0 && percent < 100 ? "Продолжить чтение  ›" : "Открыть книгу  ›");
        resume.setVisibility(home != null && home.current != null && home.current.getId() != book.getId()
                ? VISIBLE : GONE);
        if (selectedId != book.getId()) {
            selectedId = book.getId();
            state.edit().putLong("selected_book_id", selectedId).apply();
        }
    }

    private void showMainMenu() {
        if (home == null) return;
        PopupMenu popup = new PopupMenu(getContext(), menu);
        menuAction(popup, "Библиотека", home.library);
        menuAction(popup, "Поиск книг", home.search);
        menuAction(popup, "Статистика", home.statistics);
        menuAction(popup, "Настройки", home.settings);
        popup.show();
    }

    private void menuAction(PopupMenu popup, String title, Function0 callback) {
        if (callback != null) popup.getMenu().add(title).setOnMenuItemClickListener(item -> {
            callback.invoke();
            return true;
        });
    }

    private TextView link(String title, Runnable callback) {
        TextView view = NoirUi.flatControl(getContext(), title, callback);
        view.setTextColor(NoirHomeStyle.ACCENT);
        return view;
    }

    private static TextView bookText(Context context, int size, int color, Typeface face) {
        TextView text = NoirUi.text(context, "", size, color, face);
        text.setMaxLines(2);
        text.setEllipsize(TextUtils.TruncateAt.END);
        return text;
    }

    private static String title(Book book) {
        return TextUtils.isEmpty(book.getTitle()) ? "Без названия" : book.getTitle();
    }

    private LinearLayout row() {
        LinearLayout row = new LinearLayout(getContext());
        row.setBaselineAligned(false);
        row.setGravity(Gravity.CENTER_VERTICAL);
        return row;
    }

    private int dp(float size) { return VeloraDesign.dp(getContext(), size); }

    private static void action(Function0 callback) {
        if (callback != null) callback.invoke();
    }
}
