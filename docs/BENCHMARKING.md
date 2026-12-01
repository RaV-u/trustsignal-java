# Verification fan-out benchmark

`VerificationFanoutBenchmark` compares a sequential loop with one virtual
thread per synthetic verification item. It measures scheduling overhead in a
small, isolated workload; it is not a production latency claim.

## Reproduce the comparison

Use JDK 21 or newer and run:

```shell
./gradlew --no-daemon jmh
```

The task uses three warm-up iterations, five measurement iterations, and one
fork for both `count=100` and `count=1000`. It writes the machine-readable JMH
result to `build/reports/jmh/results.json`.

To choose different JMH options, replace all defaults with `jmhArgs`:

```shell
./gradlew --no-daemon jmh -PjmhArgs='-wi 5 -i 10 -f 2 -p count=1000'
```

## Record the environment

Keep the raw JSON result and capture the following next to any published
comparison:

```shell
java -version
./gradlew --version
uname -a
git rev-parse HEAD
```

Also record the CPU model, logical processor count, memory, power mode, and
whether the run occurred in a VM or container. Run both benchmarks in the same
JMH invocation so they share the same configuration and host conditions.

Do not copy a result from another machine or infer missing numbers. JMH reports
throughput in operations per second here; compare the `score`, error, sample
count, parameters, and JVM metadata from the generated JSON rather than
presenting a single ratio without its context.
