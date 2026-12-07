package interpreter.model.adt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MyListTest {
    private IList<Integer> list;

    @BeforeEach
    void setUp(){
        list = new MyList<>();
    }

    @Test
    void addAndGetTest(){
        list.add(10);
        list.add(20);
        assertEquals(10, list.get(0));
        assertEquals(20,list.get((1)));
    }

    @Test
    void sizeTest(){
        assertEquals(0,list.size());
        list.add(10);
        assertEquals(1, list.size());
    }

    @Test
    void toListKeepsOrder(){
        list.add(10);
        list.add(20);
        assertEquals(List.of(10,20),list.toList());

    }

    @Test
    void concurrentAddsToTheOutputListAreAllKept() {
        IList<Integer> out = new MyList<>();
        try (var executor = Executors.newFixedThreadPool(8)) {
            IntStream.range(0, 10_000).forEach(i -> executor.submit(() -> out.add(i)));
        }
        assertEquals(10_000, out.size());
    }

}
