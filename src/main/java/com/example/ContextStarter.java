package com.example;

import io.micronaut.context.ApplicationContext;

/**
 * Standalone entry point that starts a Micronaut context and triggers
 * @Refreshable bean resolution to reproduce the "Recursive update" bug.
 *
 * Exit code 42 = "Recursive update" detected.
 * Exit code 0  = context started successfully.
 * Exit code 1  = other error.
 */
public class ContextStarter {
    public static void main(String[] args) {
        try {
            ApplicationContext ctx = ApplicationContext.run();
            // getBean returns the scoped proxy. Calling process() forces
            // RefreshScope.getOrCreate() to actually create the bean,
            // which triggers nested computeIfAbsent via @PostConstruct chains.
            String result = ctx.getBean(com.example.service.ServiceA.class).process();
            System.out.println("Result: " + result);
            ctx.close();
            System.exit(0);
        } catch (Exception e) {
            if (containsRecursiveUpdate(e)) {
                System.err.println("RECURSIVE UPDATE DETECTED");
                e.printStackTrace(System.err);
                System.exit(42);
            }
            e.printStackTrace(System.err);
            System.exit(1);
        }
    }

    private static boolean containsRecursiveUpdate(Throwable e) {
        Throwable current = e;
        while (current != null) {
            if (current instanceof IllegalStateException
                && current.getMessage() != null
                && current.getMessage().contains("Recursive update")) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}
