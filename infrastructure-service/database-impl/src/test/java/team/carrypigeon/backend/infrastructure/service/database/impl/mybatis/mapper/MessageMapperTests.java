package team.carrypigeon.backend.infrastructure.service.database.impl.mybatis.mapper;

import java.lang.reflect.Method;
import java.util.Arrays;
import org.apache.ibatis.annotations.Select;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 消息 Mapper SQL 契约测试。
 * 职责：保护时间线查询 SQL 的动态比较运算符写法，避免 CDATA 被原样发给 MySQL。
 * 边界：只读取注解 SQL 文本，不访问真实数据库。
 */
@Tag("contract")
class MessageMapperTests {

    /**
     * 验证 after 查询把大于号放在 script + CDATA 内。
     * 没有 script 时 MyBatis 会把 {@code <![CDATA[ > ]]>} 当作字面量发给数据库，around_mid 会 500。
     */
    @Test
    @DisplayName("find by channel id after wraps comparison in script cdata")
    void findByChannelIdAfter_sql_wrapsComparisonInScriptCdata() throws Exception {
        String sql = selectSql("findByChannelIdAfter");

        assertTrue(sql.contains("<script>"), sql);
        assertTrue(sql.contains("</script>"), sql);
        assertTrue(sql.contains("<![CDATA[ > ]]>"), sql);
        assertTrue(sql.contains("#{afterMessageId}"), sql);
    }

    /**
     * 验证 before 查询同样使用 script + CDATA，避免后续改 after 时破坏既有历史列表路径。
     */
    @Test
    @DisplayName("find by channel id before wraps comparison in script cdata")
    void findByChannelIdBefore_sql_wrapsComparisonInScriptCdata() throws Exception {
        String sql = selectSql("findByChannelIdBefore");

        assertTrue(sql.contains("<script>"), sql);
        assertTrue(sql.contains("<![CDATA[ < ]]>"), sql);
    }

    private static String selectSql(String methodName) throws Exception {
        Method method = Arrays.stream(MessageMapper.class.getDeclaredMethods())
                .filter(candidate -> candidate.getName().equals(methodName))
                .findFirst()
                .orElseThrow();
        return String.join(" ", method.getAnnotation(Select.class).value());
    }
}
