package com.csstudy.backend.mapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// 모든 매퍼가 함께 쓰는 기본 동작. insert, update, findById 같은 SQL은 매퍼마다 XML(resources/mapper)에 적혀 있고,
// 여기서는 그 SQL을 묶어 "저장"처럼 자주 쓰는 동작을 만든다.
// MyBatis는 JPA와 달리 객체를 고쳐도 DB에 알아서 반영하지 않는다. 값을 바꿨으면 반드시 save(또는 update)를 불러야 한다
public interface CrudMapper<T, ID> {

    int insert(T entity);

    int update(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    long count();

    boolean existsById(ID id);

    int deleteById(ID id);

    int deleteAll();

    // 기본 키 값. 매퍼마다 한 줄로 구현한다
    Object idOf(T entity);

    // 기본 키를 DB가 매기지 않고 코드가 정하는 표면 true
    default boolean assignedId() { return false; }

    // 넣기 전, 고치기 전에 만든 시각 같은 값을 채운다
    default void beforeInsert(T entity) { }

    default void beforeUpdate(T entity) { }

    // 새 줄이면 넣고, 있던 줄이면 고친다
    @SuppressWarnings("unchecked")
    default <S extends T> S save(S entity) {
        Object id = idOf(entity);
        boolean isNew = id == null || (assignedId() && !existsById((ID) id));
        if (isNew) {
            beforeInsert(entity);
            insert(entity);
            return entity;
        }
        beforeUpdate(entity);
        update(entity);
        return entity;
    }

    default <S extends T> List<S> saveAll(Iterable<S> entities) {
        List<S> saved = new ArrayList<>();
        for (S entity : entities) saved.add(save(entity));
        return saved;
    }

    @SuppressWarnings("unchecked")
    default void delete(T entity) {
        deleteById((ID) idOf(entity));
    }

    default void deleteAll(Iterable<? extends T> entities) {
        for (T entity : entities) delete(entity);
    }

    default List<T> findAllById(Iterable<ID> ids) {
        List<T> found = new ArrayList<>();
        for (ID id : ids) findById(id).ifPresent(found::add);
        return found;
    }
}
