import java.util.Scanner;
import java.util.concurrent.*;

public class Main {
    private static ThreadPoolExecutor threadPoolExecutor;
    private static ScheduledExecutorService scheduledExecutorService;

    public static void main(String[] args) {
        System.out.println("ThreadPoolExecutor 演示程序启动");
        System.out.println("功能包括：");
        System.out.println("- 创建线程池并提交任务");
        System.out.println("- 定时监控线程池状态");
        System.out.println("- 支持动态调整线程池参数");
        System.out.println();

        // 初始化线程池
        initializeThreadPool();

        // 启动定时监控任务
        startMonitoring();

        // 提交一些任务到线程池
        submitTasks();

        // 演示动态修改参数
        demonstrateDynamicConfiguration();

        // 等待一段时间后关闭
        new Thread(() -> {
            try {
                Thread.sleep(40000); // 运行40秒
                System.out.println("\n--- 关闭线程池 ---");
                scheduledExecutorService.shutdown();
                threadPoolExecutor.shutdown();
                if (!threadPoolExecutor.awaitTermination(10, TimeUnit.SECONDS)) {
                    threadPoolExecutor.shutdownNow();
                }
                System.out.println("程序结束");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    private static void initializeThreadPool() {
        int corePoolSize = 2;
        int maximumPoolSize = 4;
        long keepAliveTime = 60L;
        
        BlockingQueue<Runnable> workQueue = new LinkedBlockingQueue<>(100);
        threadPoolExecutor = new ThreadPoolExecutor(
                corePoolSize,
                maximumPoolSize,
                keepAliveTime,
                TimeUnit.SECONDS,
                workQueue,
                new ThreadFactory() {
                    private int counter = 0;
                    @Override
                    public Thread newThread(Runnable r) {
                        return new Thread(r, "WorkerThread-" + (++counter));
                    }
                },
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
        System.out.println("线程池初始化完成: corePoolSize=" + corePoolSize + 
                          ", maximumPoolSize=" + maximumPoolSize + 
                          ", workQueueCapacity=100");
    }

    private static void startMonitoring() {
        scheduledExecutorService = Executors.newSingleThreadScheduledExecutor();
        scheduledExecutorService.scheduleAtFixedRate(() -> {
            System.out.println("\n=== 线程池状态监控 ===");
            System.out.println("核心线程数 (corePoolSize): " + threadPoolExecutor.getCorePoolSize());
            System.out.println("最大线程数 (maximumPoolSize): " + threadPoolExecutor.getMaximumPoolSize());
            System.out.println("当前活跃线程数: " + threadPoolExecutor.getActiveCount());
            System.out.println("池中线程数: " + threadPoolExecutor.getPoolSize());
            System.out.println("工作队列大小 (workQueueSize): " + threadPoolExecutor.getQueue().size());
            System.out.println("已完成任务数: " + threadPoolExecutor.getCompletedTaskCount());
            System.out.println("总任务数: " + threadPoolExecutor.getTaskCount());
            System.out.println("===================");
        }, 0, 5, TimeUnit.SECONDS); // 每5秒打印一次状态
    }

    private static void submitTasks() {
        System.out.println("\n开始提交任务...");
        for (int i = 0; i < 10; i++) {
            final int taskId = i;
            threadPoolExecutor.submit(() -> {
                System.out.println("任务 " + taskId + " 开始执行，线程: " + Thread.currentThread().getName());
                try {
                    // 模拟任务执行，进行sleep
                    Thread.sleep(8000); // 休眠8秒
                } catch (InterruptedException e) {
                    System.out.println("任务 " + taskId + " 被中断");
                    Thread.currentThread().interrupt();
                }
                System.out.println("任务 " + taskId + " 执行完成，线程: " + Thread.currentThread().getName());
            });
            
            try {
                // 控制任务提交速度
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private static void demonstrateDynamicConfiguration() {
        // 演示动态修改参数
        new Thread(() -> {
            try {
                Thread.sleep(15000); // 等待15秒后开始动态修改
                System.out.println("\n--- 动态修改线程池参数 ---");
                
                // 动态修改核心线程数
                threadPoolExecutor.setCorePoolSize(3);
                System.out.println("核心线程数已修改为: 3");

                Thread.sleep(5000); // 等待5秒
                // 动态修改最大线程数
                threadPoolExecutor.setMaximumPoolSize(6);
                System.out.println("最大线程数已修改为: 6");

                Thread.sleep(5000); // 等待5秒
                // 提交更多任务
                for (int i = 10; i < 15; i++) {
                    final int taskId = i;
                    threadPoolExecutor.submit(() -> {
                        System.out.println("新任务 " + taskId + " 开始执行，线程: " + Thread.currentThread().getName());
                        try {
                            Thread.sleep(6000); // 休眠6秒
                        } catch (InterruptedException e) {
                            System.out.println("新任务 " + taskId + " 被中断");
                            Thread.currentThread().interrupt();
                        }
                        System.out.println("新任务 " + taskId + " 执行完成，线程: " + Thread.currentThread().getName());
                    });
                }
                System.out.println("额外的5个任务已提交");

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }
}