package Del3;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class BlackboxEngineTest {
    @Test
    void firstBatch() throws Exception {
        BlackboxTestEngine.run(Path.of("src/test/resources/Del3"), 1);
    }

    @Test
    void improvedBatches() throws Exception {
        BlackboxTestEngine.run(Path.of("src/test/resources/Del3"), 2);
    }
}
