package com.example.saga.common;

/**
 * Saga 단계를 나타내는 인터페이스
 * 각 서비스는 이 인터페이스를 구현하여 트랜잭션과 보상 로직을 정의합니다.
 *
 * @param <T> 컨텍스트 타입
 */
public interface SagaStep<T> {

    /**
     * 서비스 이름 반환
     */
    String getName();

    /**
     * 트랜잭션 실행
     *
     * @param context 실행에 필요한 컨텍스트
     * @return 실행 결과
     */
    StepResult execute(T context);

    /**
     * 보상 트랜잭션 실행 (롤백)
     *
     * @param context 보상에 필요한 컨텍스트
     * @return 보상 결과
     */
    StepResult compensate(T context);
}

