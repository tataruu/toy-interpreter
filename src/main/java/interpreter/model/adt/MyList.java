package interpreter.model.adt;


import java.util.ArrayList;
import java.util.List;

public class MyList<T> implements IList<T> {
    private List<T> list;
    public MyList(){
        this.list = new ArrayList<>();
    }

    @Override
    public synchronized void add(T elem){
        list.add(elem);
    }

    @Override
    public synchronized T get(int index){
        return list.get(index);

    }

    @Override
    public synchronized int size(){
        return list.size();
    }

    @Override
    public synchronized String toString(){
        return list.toString();
    }

    @Override
    public synchronized List<T> toList() {
        return List.copyOf(list);
    }


}
