package co.com.crediya.r2dbc.helper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.*;


class ReactiveAdapterOperationsTest {

    static class Entity { String value; }
    static class Data { String value; }

    interface TestRepository extends ReactiveCrudRepository<Data, String>, ReactiveQueryByExampleExecutor<Data> {}

    ReactiveAdapterOperations<Entity, Data, String, TestRepository> adapter;

    @Mock
    TestRepository repository;

    @Mock
    ObjectMapper mapper;

    @Mock
    TransactionalOperator txOperator;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        adapter = new ReactiveAdapterOperations<>(
                repository,
                mapper,
                data -> {
                    Entity e = new Entity();
                    e.value = data.value;
                    return e;
                },
                txOperator
        ) {
        };
    }

    @Test
    void testSave() {
        Entity entity = new Entity();
        entity.value = "test";
        Data data = new Data();
        data.value = "test";

        when(mapper.map(entity, Data.class)).thenReturn(data);
        when(repository.save(data)).thenReturn(Mono.just(data));
        when(txOperator.transactional(any(Mono.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StepVerifier.create(adapter.save(entity))
                .expectNextMatches(e -> e.value.equals("test"))
                .verifyComplete();

        verify(repository).save(data);
    }

    @Test
    void testSaveAllEntities() {
        Entity entity1 = new Entity(); entity1.value = "1";
        Entity entity2 = new Entity(); entity2.value = "2";
        Data data1 = new Data(); data1.value = "1";
        Data data2 = new Data(); data2.value = "2";

        when(mapper.map(entity1, Data.class)).thenReturn(data1);
        when(mapper.map(entity2, Data.class)).thenReturn(data2);
        when(repository.saveAll(any(Flux.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(txOperator.transactional(any(Flux.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StepVerifier.create(adapter.saveAllEntities(Flux.just(entity1, entity2)))
                .expectNextMatches(e -> e.value.equals("1"))
                .expectNextMatches(e -> e.value.equals("2"))
                .verifyComplete();

        verify(repository).saveAll(any(Flux.class));
    }


    @Test
    void testFindById() {
        Data data = new Data(); data.value = "found";

        when(repository.findById("id1")).thenReturn(Mono.just(data));
        when(txOperator.transactional(any(Mono.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StepVerifier.create(adapter.findById("id1"))
                .expectNextMatches(e -> e.value.equals("found"))
                .verifyComplete();
    }

    @Test
    void testFindAll() {
        Data data1 = new Data(); data1.value = "1";
        Data data2 = new Data(); data2.value = "2";

        when(repository.findAll()).thenReturn(Flux.just(data1, data2));
        when(txOperator.transactional(any(Flux.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StepVerifier.create(adapter.findAll())
                .expectNextMatches(e -> e.value.equals("1"))
                .expectNextMatches(e -> e.value.equals("2"))
                .verifyComplete();
    }
}
