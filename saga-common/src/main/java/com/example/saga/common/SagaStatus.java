package com.example.saga.common;

/**
 * Saga 실행 상태
 */
public enum SagaStatus {
    /**
     * 시작 전
     */
    PENDING,

    /**
     * 실행 중
     */
    RUNNING,

    /**
     * 성공적으로 완료
     */
    COMPLETED,

    /**
     * 실패 (보상 트랜잭션 실행 전)
     */
    FAILED,

    /**
     * 보상 트랜잭션 실행 중
     */
    COMPENSATING,

    /**
     * 보상 트랜잭션 완료 (롤백 완료)
     */
    COMPENSATED
}

