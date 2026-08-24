import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.chroma.ChromaApiVersion;
import dev.langchain4j.store.embedding.chroma.ChromaEmbeddingStore;
import dev.langchain4j.store.embedding.spring.EmbeddingStoreAutoConfigurationIT;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.testcontainers.chromadb.ChromaDBContainer;
import org.testcontainers.utility.DockerImageName;

import static dev.langchain4j.internal.Utils.randomUUID;

class ChromaV2EmbeddingStoreAutoConfigurationIT extends EmbeddingStoreAutoConfigurationIT {

    private static final ChromaDBContainer chroma =
            new ChromaDBContainer(DockerImageName.parse("chromadb/chroma:0.6.3"));

    private String collectionName;

    @BeforeEach
    void setCollectionName() {
        collectionName = "langchain4j_" + randomUUID().replace("-", "_");
    }

    @BeforeAll
    static void beforeAll() {
        chroma.start();
    }

    @AfterAll
    static void afterAll() {
        chroma.stop();
    }

    @Override
    protected Class<?> autoConfigurationClass() {
        return ChromaEmbeddingStoreAutoConfiguration.class;
    }

    @Override
    protected Class<? extends EmbeddingStore<TextSegment>> embeddingStoreClass() {
        return ChromaEmbeddingStore.class;
    }

    @Override
    protected String[] properties() {
        return new String[]{
                "langchain4j.chroma.api-version=" + ChromaApiVersion.V2,
                "langchain4j.chroma.base-url=" + chroma.getEndpoint(),
                "langchain4j.chroma.tenant-name=default_tenant",
                "langchain4j.chroma.database-name=default_database",
                "langchain4j.chroma.collection-name=" + collectionName
        };
    }

    @Override
    protected String dimensionPropertyKey() {
        return "langchain4j.chroma.dimension";
    }
}