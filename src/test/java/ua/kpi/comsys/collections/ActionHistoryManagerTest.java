package ua.kpi.comsys.collections;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ActionHistoryManagerTest {
    @Test
    void newManagerHasNoActions() {
        var history = new ActionHistoryManager(3);
        assertNull(history.undo());
        assertNull(history.peekRecentAction());
        assertTrue(history.getHistory().isEmpty());
        assertEquals(0, history.getHistorySize());
    }

    @Test
    void evictsOldestAndUndoesNewestInOrder() {
        var history = new ActionHistoryManager(3);
        history.performAction("Відкрити");
        history.performAction("Перейменувати");
        history.performAction("Зберегти");
        assertEquals("Зберегти", history.peekRecentAction());
        assertEquals(3, history.getHistorySize());

        history.performAction("Експортувати");
        assertEquals(List.of("Експортувати", "Зберегти", "Перейменувати"), history.getHistory());
        assertEquals("Експортувати", history.undo());
        assertEquals("Зберегти", history.undo());
        assertEquals("Перейменувати", history.undo());
        assertNull(history.undo());
    }

    @Test
    void capacityOneRetainsOnlyTheNewestAction() {
        var history = new ActionHistoryManager(1);
        history.performAction("Перша");
        history.performAction("Друга");
        assertEquals(List.of("Друга"), history.getHistory());
    }

    @Test
    void snapshotAndManagerCanChangeIndependently() {
        var history = new ActionHistoryManager(2);
        history.performAction("Зберегти чернетку");
        var snapshot = history.getHistory();

        history.performAction("Додати примітку");
        assertEquals(List.of("Зберегти чернетку"), snapshot);
        snapshot.clear();
        assertEquals(2, history.getHistorySize());
    }

    @Test
    void clearResetsHistoryAndAllowsNewActions() {
        var history = new ActionHistoryManager(2);
        history.performAction("Експорт");
        history.clear();
        assertEquals(0, history.getHistorySize());
        assertNull(history.peekRecentAction());
        history.performAction("Друк");
        assertEquals("Друк", history.undo());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
    void rejectsInvalidCapacity(int capacity) {
        assertEquals("maxCapacity must be greater than 0",
                assertThrows(IllegalArgumentException.class, () -> new ActionHistoryManager(capacity)).getMessage());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t\n"})
    void rejectsInvalidActionWithoutEvictingValidAction(String action) {
        var history = new ActionHistoryManager(1);
        history.performAction("Збережена дія");
        assertEquals("Action cannot be null or blank",
                assertThrows(IllegalArgumentException.class, () -> history.performAction(action)).getMessage());
        assertEquals(List.of("Збережена дія"), history.getHistory());
    }
}
