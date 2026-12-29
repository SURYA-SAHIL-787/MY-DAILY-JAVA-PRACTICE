public class DispatchPuzzle {

    static class Base<T> {
        String name = "base";

        Base() {
            System.out.println("init " + describe());
        }

        String describe() { return name; }

        String pick(T x) { return "Base<T>"; }

        String pick(Number x) { return "Base<Number>"; }

        static String kind() { return "Base"; }
    }

    static class Child extends Base<String> {
        String name = "child";

        @Override
        String describe() {
            return super.name + "/" + name;
        }

        @Override
        String pick(String x) { return "Child<String>"; }

        @Override
        String pick(Number x) { return "Child<Number>"; }

        String pick(Integer x) { return "Child<Integer>"; }

        static String kind() { return "Child"; }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void main(String[] args) {

        Base<String> b = new Child();
        Child c = (Child) b;
        Base raw = b;
        Object value = 7;

        System.out.println(b.name + "/" + c.name);
        System.out.println(b.kind() + "/" + c.kind());
        System.out.println(b.describe());

        System.out.println(b.pick(7));
        System.out.println(c.pick(7));
        System.out.println(raw.pick(7));
        System.out.println(raw.pick("7"));

        try {
            System.out.println(raw.pick(value));
        } catch (ClassCastException e) {
            System.out.println(e.getClass().getSimpleName());
        }

        // System.out.println(c.pick(null));
        // System.out.println(b.pick(value));
    }
}
