package fr.ephemere;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.task.AsyncTaskExecutor;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class VirtualThreadsTests {

    private final AsyncTaskExecutor applicationTaskExecutor;

    @Autowired
    VirtualThreadsTests(@Qualifier("applicationTaskExecutor") AsyncTaskExecutor applicationTaskExecutor) {
        this.applicationTaskExecutor = applicationTaskExecutor;
    }

    @Test
    void should_run_application_tasks_on_virtual_threads() throws Exception {
        boolean ranOnVirtualThread = applicationTaskExecutor
                .submit(() -> Thread.currentThread().isVirtual())
                .get();

        assertThat(ranOnVirtualThread).isTrue();
    }
}
