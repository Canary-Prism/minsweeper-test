package canaryprism.minsweepertest;

import canaryprism.minsweeper.BoardSize;
import canaryprism.minsweeper.ConventionalSize;
import canaryprism.minsweeper.GameStatus;
import canaryprism.minsweeper.MinsweeperGame;
import canaryprism.minsweeper.solver.Solver;

import java.util.ServiceLoader;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public class Main {
    
    private static final Solver SOLVER = Solver.getDefault();
    private static final Solver GENERATOR = ServiceLoader.load(Solver.class)
            .stream()
            .map(ServiceLoader.Provider::get)
            .filter((e) -> e.getClass().getName().equals("canaryprism.minsweeper.solver.impl.start.ZeroStart"))
            .findAny()
            .orElseThrow();
    
    public static void main(String[] args) {
        System.out.println("started");
        
//        Thread.currentThread().setPriority(Thread.MIN_PRIORITY);
        
        var solvable_beginner = new AtomicLong();
        var count_beginner = new AtomicLong();
        var solvable_intermediate = new AtomicLong();
        var count_intermediate = new AtomicLong();
        var solvable_expert = new AtomicLong();
        var count_expert = new AtomicLong();
        
        Runnable log = () -> {
            System.out.printf("    beginner: %s/%s solvable\n", solvable_beginner.get(), count_beginner.get());
            System.out.printf("intermediate: %s/%s solvable\n", solvable_intermediate.get(), count_intermediate.get());
            System.out.printf("      expert: %s/%s solvable\n", solvable_expert.get(), count_expert.get());
        };
        
        Runtime.getRuntime().addShutdownHook(new Thread(log));
        
        run(ConventionalSize.BEGINNER.size, solvable_beginner, count_beginner);
        run(ConventionalSize.INTERMEDIATE.size, solvable_intermediate, count_intermediate);
        run(ConventionalSize.EXPERT.size, solvable_expert, count_expert);

        
        var ex = Executors.newSingleThreadScheduledExecutor();
        

        ex.scheduleWithFixedDelay(log, 0, 1, TimeUnit.MINUTES);
        
    }
    
    private static void run(BoardSize size, AtomicLong solvable, AtomicLong count) {
        var game = new MinsweeperGame(size);
        Thread.ofPlatform().start(() -> {
            while (true) {
                
                game.start(GENERATOR);
                game.leftClick(size.width() / 2, size.height() / 2);
                
                SOLVER.solve(game);
                
                if (game.getGameState().status() == GameStatus.WON) {
                    solvable.incrementAndGet();
                }
                count.incrementAndGet();
//                try {
//                    Thread.sleep(1);
//                } catch (InterruptedException ignored) {
//                }
            }
        });
    }

}