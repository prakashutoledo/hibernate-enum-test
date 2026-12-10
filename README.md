# Hibernate ordinal enum benchmark

This JMH benchmark measures query time and allocation when Hibernate reads ordinal-mapped enums. Each operation loads 10,000 entities from an in-memory H2 database using a stateless session. The benchmark covers enums with 1, 16, 64, 65, 128, and 320 constants. Schema creation and data loading happen during trial setup.

## Run the benchmark

Use a JDK 17 installation. The Gradle wrapper handles the build and runs JMH.

| Gradle option | Hibernate ORM version |
| --- | --- |
| `-Porm=hibernate5` | 5.6.15.Final (Jakarta variant) |
| `-Porm=hibernate6` | 6.6.59.Final |
| `-Porm=hibernate7` | 7.4.18.Final (default) |
| `-Porm=snapshot` | 8.1.0-SNAPSHOT (local patched build) |

Run the full set of enum sizes for Hibernate 7:

```sh
./gradlew jmh -Porm=hibernate7
```

By default, each size runs in one fork with five 5-second warmup iterations and five 5-second measurement iterations. For a shorter run, choose specific sizes:

```sh
./gradlew jmh -Porm=hibernate7 -PenumSizes=1,320
```

Run comparison variants one at a time on the same JDK and with the same JMH settings.

### Local snapshot

The snapshot variant expects Hibernate ORM built locally with the enum constants cache change. From the Hibernate ORM checkout, publish the patched build and its platform BOM to Maven Local:

```sh
./gradlew :hibernate-platform:publishToMavenLocal :hibernate-core:publishToMavenLocal
```

Then run `./gradlew jmh -Porm=snapshot` from this benchmark project.

## Results

JMH writes one JSON file per variant under `build/results/jmh/`. The default score is average query time in milliseconds per operation. With the GC profiler enabled, `gc.alloc.rate.norm` reports bytes allocated per operation. One operation is one query loading 10,000 entities.

The released versions provide context for the allocation cost. To isolate the effect of the cache change, compare builds from the same Hibernate revision before and after applying the patch.
