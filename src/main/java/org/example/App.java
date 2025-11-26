package org.example;

import org.example.ratelimiter.RateLimitResult;
import org.example.ratelimiter.RateLimiter;
import org.example.ratelimiter.TokenBucketRateLimiter;

import java.util.Scanner;

public class App {

    public static void main(String[] args) {

        RateLimiter limiter = new TokenBucketRateLimiter(
                5,   // capacity: max 5 requestů v bucketu
                1    // refill: 1 token za sekundu
        );

        System.out.println("=== Simple Single-node Rate Limiter Demo ===");
        System.out.println("Rate limit: 5 requests max, refill 1 req/sec");
        System.out.println("ClientId is hardcoded as 'demoClient'");
        System.out.println("Press ENTER to send request. Write 'exit' to quit.");
        System.out.println();

        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("Request > ");
            String line = scanner.nextLine();

            if (line.equalsIgnoreCase("exit")) {
                System.out.println("Bye!");
                break;
            }

            RateLimitResult result = limiter.allowRequest("demoClient");

            if (result.allowed()) {
                System.out.println("✔ Request allowed. Remaining tokens: " + result.remainingTokens());
            } else {
                System.out.println("✖ Request rejected. Retry after: "
                        + result.retryAfter().toSeconds() + "s");
            }
        }
    }
}