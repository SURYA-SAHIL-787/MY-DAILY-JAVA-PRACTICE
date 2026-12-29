import java.util.*;

public class CouponMaze {

    static class Edge {
        final int to, weight;

        Edge(int to, int weight) {
            this.to = to;
            this.weight = weight;
        }

        int accept(Fare f) {
            return f.cost(this);
        }
    }

    static final class Express extends Edge {

        Express(int to, int weight) {
            super(to, weight);
        }

        // BONUS: What happens if you uncomment this?
        /*
        @Override
        int accept(Fare f) {
            return f.cost(this);
        }
        */
    }

    static class Fare {

        int cost(Edge e) {
            return e.weight;
        }

        int cost(Express e) {
            return 0;
        }
    }

    static final class Half extends Fare {

        @Override
        int cost(Edge e) {
            return e.weight / 2;
        }
    }

    static final String NAMES = "SABCT";

    static final List<List<Edge>> G = List.of(

        List.of(
            new Edge(1, 8),
            new Edge(2, 2),
            new Edge(4, 30)
        ),

        List.of(
            new Edge(3, 2),
            new Express(4, 12)
        ),

        List.of(
            new Edge(1, 1),
            new Edge(3, 7)
        ),

        List.of(
            new Edge(2, 1),
            new Edge(4, 9)
        ),

        List.of()
    );

    record State(int v, int used, long dist)
            implements Comparable<State> {

        @Override
        public int compareTo(State s) {

            int cmp = Long.compare(dist, s.dist);

            if (cmp == 0) {
                cmp = Integer.compare(v, s.v);
            }

            return cmp != 0
                    ? cmp
                    : Integer.compare(used, s.used);
        }
    }

    static void offer(
            PriorityQueue<State> q,
            long[][] d,
            int v,
            int u,
            long x) {

        if (x < d[v][u]) {
            d[v][u] = x;
            q.add(new State(v, u, x));
        }
    }

    static void solve(Fare f) {

        long[][] d = new long[G.size()][2];

        for (long[] row : d) {
            Arrays.fill(row, Long.MAX_VALUE);
        }

        PriorityQueue<State> q = new PriorityQueue<>();

        offer(q, d, 0, 0, 0);

        while (!q.isEmpty()) {

            State s = q.remove();

            boolean stale = s.dist != d[s.v][s.used];

            System.out.printf(
                "%c%d=%d%s ",
                NAMES.charAt(s.v),
                s.used,
                s.dist,
                stale ? "*" : ""
            );

            if (stale) {
                continue;
            }

            for (Edge e : G.get(s.v)) {

                offer(
                    q, d, e.to,
                    s.used,
                    s.dist + e.weight
                );

                if (s.used == 0) {

                    offer(
                        q, d, e.to,
                        1,
                        s.dist + e.accept(f)
                    );
                }
            }
        }

        System.out.println(
            "best=" + Math.min(d[4][0], d[4][1])
        );
    }

    public static void main(String[] args) {

        Fare f = new Half();

        Express x = new Express(4, 12);

        System.out.println(
            f.cost(x) + " " + x.accept(f)
        );

        solve(new Fare());

        solve(f);
    }
}
