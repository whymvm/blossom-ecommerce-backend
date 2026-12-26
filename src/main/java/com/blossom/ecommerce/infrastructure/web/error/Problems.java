package com.blossom.ecommerce.infrastructure.web.error;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

public final class Problems {

    private static final String CODE = "code";

    private Problems() {
    }

    public static ProblemDetail of(HttpStatus status, String code, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        addCode(problem, code);
        return problem;
    }

    static void addCode(ProblemDetail problem, String code) {
        problem.setProperty(CODE, code);
    }

    static boolean hasCode(ProblemDetail problem) {
        return problem.getProperties() != null && problem.getProperties().containsKey(CODE);
    }

}
