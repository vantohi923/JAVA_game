package PaooGame;

public abstract class Observer<T> {
    public Observer() {}
    public abstract void update(T data);
}
