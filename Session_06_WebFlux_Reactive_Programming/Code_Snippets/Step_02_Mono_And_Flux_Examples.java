// ============================================================
// SNIPPET 02: Mono and Flux — Side by Side Examples
// ============================================================
// This is your cheat sheet for understanding the two reactive types.
// Run each example mentally and predict the output.
// ============================================================

package com.aptech.webflux;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.time.Duration;
import java.util.List;

public class MonoFluxExamples {

    public static void main(String[] args) throws InterruptedException {

        System.out.println("====== MONO EXAMPLES ======");

        // ── Mono: a single value ─────────────────────────────
        Mono<String> greetingMono = Mono.just("Hello, Reactive World!");
        greetingMono.subscribe(value -> System.out.println("Mono value: " + value));
        // Output: Mono value: Hello, Reactive World!

        // ── Mono: empty (like Optional.empty()) ─────────────
        Mono<String> emptyMono = Mono.empty();
        emptyMono.subscribe(
            value    -> System.out.println("Got: " + value),
            error    -> System.out.println("Error!"),
            ()       -> System.out.println("Completed with no value!")
        );
        // Output: Completed with no value!
        //         (The first lambda never runs — there's no value)

        // ── Mono: from an Optional ───────────────────────────
        // Use this when your database query might return null
        String rawValue = null;
        Mono.justOrEmpty(rawValue)
            .defaultIfEmpty("DEFAULT VALUE")  // if empty, use this fallback
            .subscribe(v -> System.out.println("Result: " + v));
        // Output: Result: DEFAULT VALUE

        // ── Mono: map transformation ─────────────────────────
        Mono<Integer> numberMono = Mono.just("Hello")
                                       .map(s -> s.length()); // "Hello" → 5
        numberMono.subscribe(n -> System.out.println("Length: " + n));
        // Output: Length: 5


        System.out.println("\n====== FLUX EXAMPLES ======");

        // ── Flux: from individual items ──────────────────────
        Flux<String> nameFlux = Flux.just("Alice", "Bob", "Charlie");
        nameFlux.subscribe(name -> System.out.println("Name: " + name));
        // Output:
        // Name: Alice
        // Name: Bob
        // Name: Charlie

        // ── Flux: from a List ────────────────────────────────
        List<Integer> numbers = List.of(1, 2, 3, 4, 5);
        Flux.fromIterable(numbers)
            .subscribe(n -> System.out.println("Number: " + n));
        // Output: Number: 1, Number: 2, Number: 3, Number: 4, Number: 5

        // ── Flux: filter operator ────────────────────────────
        Flux.fromIterable(numbers)
            .filter(n -> n % 2 == 0)  // keep only even numbers
            .subscribe(n -> System.out.println("Even: " + n));
        // Output: Even: 2, Even: 4

        // ── Flux: map operator ───────────────────────────────
        Flux.fromIterable(numbers)
            .map(n -> n * n)  // square each number
            .subscribe(n -> System.out.println("Squared: " + n));
        // Output: Squared: 1, Squared: 4, Squared: 9, Squared: 16, Squared: 25

        // ── Flux: chain multiple operators ───────────────────
        Flux.fromIterable(numbers)
            .filter(n -> n > 2)      // Step 1: keep 3, 4, 5
            .map(n -> n * 10)        // Step 2: multiply by 10 → 30, 40, 50
            .take(2)                 // Step 3: only take first 2 → 30, 40
            .subscribe(n -> System.out.println("Processed: " + n));
        // Output: Processed: 30, Processed: 40

        // ── Flux: with all three subscriber callbacks ─────────
        Flux.just("A", "B", "C")
            .subscribe(
                item     -> System.out.println("Received: " + item),    // onNext
                error    -> System.out.println("Error: " + error),      // onError
                ()       -> System.out.println("All items processed!")  // onComplete
            );
        // Output:
        // Received: A
        // Received: B
        // Received: C
        // All items processed!

        // ── Flux: with delay (async simulation) ──────────────
        // (Uncomment to run — it will sleep 3 seconds total)
        // Flux.just("First", "Second", "Third")
        //     .delayElements(Duration.ofSeconds(1))
        //     .subscribe(item -> System.out.println("Delayed: " + item));
        // Thread.sleep(4000); // Wait for completion
    }
}
