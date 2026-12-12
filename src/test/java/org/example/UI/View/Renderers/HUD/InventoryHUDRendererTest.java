package org.example.UI.View.Renderers.HUD;

import org.example.Inventory.InventoryItem;
import org.example.Inventory.ItemType;
import org.example.UI.View.GameViewport;
import org.example.UI.View.Renderers.HUD.Records.Box;
import org.example.UI.View.Renderers.HUD.Records.InventoryLayout;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.example.UI.View.Renderers.HUD.Records.InventoryLayout.COLUMNS;
import static org.example.UI.View.Renderers.HUD.Records.InventoryLayout.PAGE_SIZE;
import static org.example.UI.View.Renderers.HUD.Records.InventoryLayout.ROWS;
import static org.junit.jupiter.api.Assertions.*;

class InventoryHUDRendererTest {
    private final InventoryHUDRenderer menu = new InventoryHUDRenderer();
    private final GameViewport view = GameViewport.fit(800, 600);

    @Test
    void emptyInventoryHasNoSelectableSlot() {
        var items = gifts(0);
        menu.changePage(items, 1);
        menu.move(items, 1, 1);
        assertFalse(click(view, items, InventoryLayout.fit(view).slot(0)));
        assertNull(menu.selectedItem(items));
    }

    @Test
    void removingTheLastGiftOnAPageReturnsToThePreviousPage() {
        var items = gifts(PAGE_SIZE + 1);
        menu.changePage(items, 1);
        assertSame(items.getLast(), menu.selectedItem(items));
        items.removeLast();
        assertSame(items.getLast(), menu.selectedItem(items));
        assertTrue(click(view, items, InventoryLayout.fit(view).slot(0)));
        assertSame(items.getFirst(), menu.selectedItem(items));
    }

    @Test
    void pageChangesPreserveTheSlotAndClampAtBothEnds() {
        var items = gifts(2 * PAGE_SIZE + 1);
        menu.move(items, 1, 0);
        menu.changePage(items, -1);
        assertSame(items.get(1), menu.selectedItem(items));
        menu.changePage(items, 1);
        assertSame(items.get(PAGE_SIZE + 1), menu.selectedItem(items));
        menu.changePage(items, 1);
        assertSame(items.getLast(), menu.selectedItem(items));
        menu.changePage(items, 1);
        assertSame(items.getLast(), menu.selectedItem(items));
        menu.changePage(items, -1);
        assertSame(items.get(PAGE_SIZE), menu.selectedItem(items));
    }

    @Test
    void arrowsStopAtColumnEdgesAndMoveAcrossPageBoundaries() {
        var items = gifts(PAGE_SIZE + 2);
        menu.move(items, COLUMNS - 1, ROWS - 1);
        menu.move(items, 1, 0);
        assertSame(items.get(PAGE_SIZE - 1), menu.selectedItem(items));
        menu.move(items, 0, 1);
        assertSame(items.getLast(), menu.selectedItem(items));
        menu.move(items, 0, -1);
        assertSame(items.get(PAGE_SIZE - COLUMNS + 1), menu.selectedItem(items));
    }

    @Test
    void slotCentersTargetTheVisiblePageAcrossAspectRatios() {
        var items = gifts(2 * PAGE_SIZE);
        menu.changePage(items, 1);
        for (var viewport : List.of(view, GameViewport.fit(1920, 1080), GameViewport.fit(600, 900))) {
            var layout = InventoryLayout.fit(viewport);
            for (int i = 0; i < PAGE_SIZE; i++) {
                Box slot = layout.slot(i);
                assertTrue(slot.x() >= viewport.left() && slot.x() + slot.w() <= viewport.right());
                assertTrue(slot.y() >= viewport.top() && slot.y() + slot.h() <= viewport.bottom());
                assertTrue(click(viewport, items, slot));
                assertSame(items.get(PAGE_SIZE + i), menu.selectedItem(items));
            }
        }
    }

    @Test
    void pageButtonsAndWheelNavigateWithoutConfirmingAGift() {
        var items = gifts(PAGE_SIZE + COLUMNS + 1);
        for (var viewport : List.of(view, GameViewport.fit(720, 960))) {
            var layout = InventoryLayout.fit(viewport);
            assertFalse(click(viewport, items, layout.pageButton(1)));
            assertSame(items.get(PAGE_SIZE), menu.selectedItem(items));
            Box lastColumn = layout.slot(COLUMNS - 1);
            menu.scroll(viewport, items, lastColumn.x() + 1, lastColumn.y() + 1, -40);
            assertSame(items.getLast(), menu.selectedItem(items));
            menu.scroll(viewport, items, lastColumn.x() + 1, lastColumn.y() + 1, 40);
            assertFalse(click(viewport, items, layout.pageButton(-1)));
            assertSame(items.getFirst(), menu.selectedItem(items));
        }
    }

    @Test
    void doubleClicksInGapsOrEmptySlotsCannotGiveTheSelectedGift() {
        var items = gifts(PAGE_SIZE + COLUMNS + 1);
        menu.changePage(items, 1);
        var layout = InventoryLayout.fit(view);
        Box first = layout.slot(0);
        double gapX = (first.x() + first.w() + layout.slot(1).x()) / 2;
        double gapY = (first.y() + first.h() + layout.slot(COLUMNS).y()) / 2;
        assertTrue(click(view, items, layout.slot(1)));
        for (int i = 0; i < 2; i++) {
            assertFalse(menu.selectAt(view, items, gapX, first.y() + first.h() / 2));
            assertFalse(menu.selectAt(view, items, first.x() + first.w() / 2, gapY));
            assertFalse(click(view, items, layout.slot(COLUMNS + 1)));
            assertSame(items.get(PAGE_SIZE + 1), menu.selectedItem(items));
        }
    }

    private boolean click(GameViewport viewport, List<InventoryItem> items, Box slot) {
        return menu.selectAt(viewport, items, slot.x() + slot.w() / 2, slot.y() + slot.h() / 2);
    }

    private static List<InventoryItem> gifts(int count) {
        var items = new ArrayList<InventoryItem>();
        for (int i = 0; i < count; i++) {
            items.add(new InventoryItem("gift_" + i, "Gift " + i, ItemType.GIFT, "", ""));
        }
        return items;
    }
}
