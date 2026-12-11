package fr.ephemere.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class DepartmentTests {

    @ParameterizedTest
    @ValueSource(strings = {"01", "19", "2A", "2B", "21", "69", "95", "971", "974", "976"})
    void should_accept_an_official_department_code(String code) {
        assertThat(new Department(code).code()).isEqualTo(code);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "1", "00", "20", "2C", "96", "975", "977", "2a", "690", " 69"})
    void should_refuse_a_code_that_is_not_an_official_department(String code) {
        assertThatThrownBy(() -> new Department(code)).isInstanceOf(IllegalArgumentException.class);
    }
}
