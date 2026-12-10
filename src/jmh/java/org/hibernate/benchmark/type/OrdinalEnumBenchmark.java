package org.hibernate.benchmark.type;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.TimeUnit;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.TearDown;
import org.openjdk.jmh.annotations.Warmup;

@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Fork(value = 1, jvmArgs = {"-Xms64m", "-Xmx512m"})
@Warmup(iterations = 5, time = 5)
@Measurement(iterations = 5, time = 5)
public class OrdinalEnumBenchmark {
    private static final int ROWS = 10_000;
    private static final String URL = "jdbc:h2:mem:ordinal_enum_benchmark;DB_CLOSE_DELAY=-1";

    @Param({"1", "16", "64", "65", "128", "320"})
    public int enumSize;

    private SessionFactory factory;
    private Class<?> itemType;

    @Setup(Level.Trial)
    public void setup() throws SQLException, ReflectiveOperationException {
        itemType = switch (enumSize) {
            case 1 -> Item1.class;
            case 16 -> Item16.class;
            case 64 -> Item64.class;
            case 65 -> Item65.class;
            case 128 -> Item128.class;
            case 320 -> Item320.class;
            default -> throw new IllegalArgumentException("Unsupported enum size " + enumSize);
        };
        var registry = new StandardServiceRegistryBuilder()
                .applySetting("hibernate.connection.url", URL)
                .applySetting("hibernate.hbm2ddl.auto", "create-drop")
                .applySetting("hibernate.cache.use_second_level_cache", false)
                .applySetting("hibernate.cache.use_query_cache", false)
                .applySetting("hibernate.show_sql", false)
                .applySetting("hibernate.format_sql", false)
                .applySetting("hibernate.highlight_sql", false)
                .applySetting("hibernate.use_sql_comments", false)
                .applySetting("hibernate.generate_statistics", false)
                .build();
        try {
            factory = new MetadataSources(registry).addAnnotatedClass(itemType)
                    .buildMetadata().buildSessionFactory();
        }
        catch (Exception e) {
            StandardServiceRegistryBuilder.destroy(registry);
            throw new IllegalStateException(e);
        }
        try (var connection = DriverManager.getConnection(URL);
             var statement = connection.prepareStatement(
                     "insert into OrdinalEnumItem (id, status) "
                             + "select x, mod(x, ?) from system_range(0, ?)")) {
            statement.setInt(1, enumSize);
            statement.setInt(2, ROWS - 1);
            statement.executeUpdate();
        }
        var result = readOrdinals();
        if (result.size() != ROWS) {
            throw new IllegalStateException("Unexpected ordinal query result count " + result.size());
        }
        var status = (Enum<?>) itemType.getDeclaredField("status").get(result.get(enumSize - 1));
        if (status == null || status.ordinal() != enumSize - 1) {
            throw new IllegalStateException("Unexpected status for enum size " + enumSize);
        }
    }

    @Benchmark
    public List<?> readOrdinals() {
        try (var session = factory.openStatelessSession()) {
            return session.createQuery("from OrdinalEnumItem order by id", itemType)
                    .list();
        }
    }

    @TearDown
    public void tearDown() {
        factory.close();
    }

    @Entity(name = "OrdinalEnumItem")
    public static class Item1 {
        @Id
        int id;

        @Enumerated(EnumType.ORDINAL)
        Status status;

        public enum Status {
            _0
        }
    }

    @Entity(name = "OrdinalEnumItem")
    public static class Item16 {
        @Id
        int id;

        @Enumerated(EnumType.ORDINAL)
        Status status;

        public enum Status {
            _0, _1, _2, _3, _4, _5, _6, _7, _8, _9,
            _10, _11, _12, _13, _14, _15
        }
    }

    @Entity(name = "OrdinalEnumItem")
    public static class Item64 {
        @Id
        int id;

        @Enumerated(EnumType.ORDINAL)
        Status status;

        public enum Status {
            _0, _1, _2, _3, _4, _5, _6, _7, _8, _9,
            _10, _11, _12, _13, _14, _15, _16, _17, _18, _19,
            _20, _21, _22, _23, _24, _25, _26, _27, _28, _29,
            _30, _31, _32, _33, _34, _35, _36, _37, _38, _39,
            _40, _41, _42, _43, _44, _45, _46, _47, _48, _49,
            _50, _51, _52, _53, _54, _55, _56, _57, _58, _59,
            _60, _61, _62, _63
        }
    }

    @Entity(name = "OrdinalEnumItem")
    public static class Item65 {
        @Id
        int id;

        @Enumerated(EnumType.ORDINAL)
        Status status;

        public enum Status {
            _0, _1, _2, _3, _4, _5, _6, _7, _8, _9,
            _10, _11, _12, _13, _14, _15, _16, _17, _18, _19,
            _20, _21, _22, _23, _24, _25, _26, _27, _28, _29,
            _30, _31, _32, _33, _34, _35, _36, _37, _38, _39,
            _40, _41, _42, _43, _44, _45, _46, _47, _48, _49,
            _50, _51, _52, _53, _54, _55, _56, _57, _58, _59,
            _60, _61, _62, _63, _64
        }
    }

    @Entity(name = "OrdinalEnumItem")
    public static class Item128 {
        @Id
        int id;

        @Enumerated(EnumType.ORDINAL)
        Status status;

        public enum Status {
            _0, _1, _2, _3, _4, _5, _6, _7, _8, _9,
            _10, _11, _12, _13, _14, _15, _16, _17, _18, _19,
            _20, _21, _22, _23, _24, _25, _26, _27, _28, _29,
            _30, _31, _32, _33, _34, _35, _36, _37, _38, _39,
            _40, _41, _42, _43, _44, _45, _46, _47, _48, _49,
            _50, _51, _52, _53, _54, _55, _56, _57, _58, _59,
            _60, _61, _62, _63, _64, _65, _66, _67, _68, _69,
            _70, _71, _72, _73, _74, _75, _76, _77, _78, _79,
            _80, _81, _82, _83, _84, _85, _86, _87, _88, _89,
            _90, _91, _92, _93, _94, _95, _96, _97, _98, _99,
            _100, _101, _102, _103, _104, _105, _106, _107, _108, _109,
            _110, _111, _112, _113, _114, _115, _116, _117, _118, _119,
            _120, _121, _122, _123, _124, _125, _126, _127
        }
    }

    @Entity(name = "OrdinalEnumItem")
    public static class Item320 {
        @Id
        int id;

        @Enumerated(EnumType.ORDINAL)
        Status status;

        public enum Status {
            _0, _1, _2, _3, _4, _5, _6, _7, _8, _9,
            _10, _11, _12, _13, _14, _15, _16, _17, _18, _19,
            _20, _21, _22, _23, _24, _25, _26, _27, _28, _29,
            _30, _31, _32, _33, _34, _35, _36, _37, _38, _39,
            _40, _41, _42, _43, _44, _45, _46, _47, _48, _49,
            _50, _51, _52, _53, _54, _55, _56, _57, _58, _59,
            _60, _61, _62, _63, _64, _65, _66, _67, _68, _69,
            _70, _71, _72, _73, _74, _75, _76, _77, _78, _79,
            _80, _81, _82, _83, _84, _85, _86, _87, _88, _89,
            _90, _91, _92, _93, _94, _95, _96, _97, _98, _99,
            _100, _101, _102, _103, _104, _105, _106, _107, _108, _109,
            _110, _111, _112, _113, _114, _115, _116, _117, _118, _119,
            _120, _121, _122, _123, _124, _125, _126, _127, _128, _129,
            _130, _131, _132, _133, _134, _135, _136, _137, _138, _139,
            _140, _141, _142, _143, _144, _145, _146, _147, _148, _149,
            _150, _151, _152, _153, _154, _155, _156, _157, _158, _159,
            _160, _161, _162, _163, _164, _165, _166, _167, _168, _169,
            _170, _171, _172, _173, _174, _175, _176, _177, _178, _179,
            _180, _181, _182, _183, _184, _185, _186, _187, _188, _189,
            _190, _191, _192, _193, _194, _195, _196, _197, _198, _199,
            _200, _201, _202, _203, _204, _205, _206, _207, _208, _209,
            _210, _211, _212, _213, _214, _215, _216, _217, _218, _219,
            _220, _221, _222, _223, _224, _225, _226, _227, _228, _229,
            _230, _231, _232, _233, _234, _235, _236, _237, _238, _239,
            _240, _241, _242, _243, _244, _245, _246, _247, _248, _249,
            _250, _251, _252, _253, _254, _255, _256, _257, _258, _259,
            _260, _261, _262, _263, _264, _265, _266, _267, _268, _269,
            _270, _271, _272, _273, _274, _275, _276, _277, _278, _279,
            _280, _281, _282, _283, _284, _285, _286, _287, _288, _289,
            _290, _291, _292, _293, _294, _295, _296, _297, _298, _299,
            _300, _301, _302, _303, _304, _305, _306, _307, _308, _309,
            _310, _311, _312, _313, _314, _315, _316, _317, _318, _319
        }
    }
}
