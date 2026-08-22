package com.cnc.dms.util;

import com.cnc.dms.entity.OperationLog;
import com.cnc.dms.service.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * 操作ログ記録の共通ヘルパー。
 * 各Controllerから呼び出して、CRUD操作のログを統一フォーマットで記録する。
 * operatorId が null の場合は Spring Security の認証情報から自動解決する。
 */
@Component
public class OperationLogHelper {

    private static final Logger log = LoggerFactory.getLogger(OperationLogHelper.class);

    private final OperationLogService operationLogService;

    public OperationLogHelper(OperationLogService operationLogService) {
        this.operationLogService = operationLogService;
    }

    /**
     * 操作ログを記録する。
     *
     * @param operationType 操作種別 (CREATE/UPDATE/DELETE/CHECKIN/CHECKOUT 等)
     * @param targetType    対象種別 (DORMITORY/ROOM/DEPARTMENT/EMPLOYEE/USER 等)
     * @param targetId      対象ID (文字列表現)
     * @param description   操作説明
     * @param resultStatus  結果ステータス (1=成功, 0=失敗)
     * @param operatorId    操作者ID（null の場合は Spring Security 認証情報から自動解決）
     * @param request       HTTPリクエスト (IP/URL取得用)
     */
    public void record(String operationType,
                       String targetType,
                       String targetId,
                       String description,
                       int resultStatus,
                       String operatorId,
                       HttpServletRequest request) {
        try {
            String resolvedOperator = resolveOperator(operatorId);
            OperationLog opLog = OperationLog.builder()
                    .operatorId(resolvedOperator)
                    .operationType(operationType)
                    .targetType(targetType)
                    .targetId(targetId)
                    .description(description)
                    .clientIp(getClientIp(request))
                    .requestUrl(request != null ? request.getRequestURI() : null)
                    .httpMethod(request != null ? request.getMethod() : null)
                    .resultStatus(resultStatus)
                    .createBy(resolvedOperator)
                    .build();
            operationLogService.createLog(opLog);
        } catch (Exception e) {
            // 操作ログ記録の失敗は業務処理に影響させない
            log.warn("操作ログの記録に失敗しました: type={}, target={}", operationType, targetId, e);
        }
    }

    /**
     * 成功時の操作ログを記録する（簡易版）。
     */
    public void recordSuccess(String operationType,
                              String targetType,
                              String targetId,
                              String description,
                              String operatorId,
                              HttpServletRequest request) {
        record(operationType, targetType, targetId, description, 1, operatorId, request);
    }

    /**
     * 失敗時の操作ログを記録する（簡易版）。
     */
    public void recordFailure(String operationType,
                              String targetType,
                              String targetId,
                              String description,
                              String operatorId,
                              HttpServletRequest request) {
        record(operationType, targetType, targetId, description, 0, operatorId, request);
    }

    /**
     * クライアントIPアドレスを取得する。
     */
    private String getClientIp(HttpServletRequest request) {
        if (request == null) return null;
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    /**
     * 操作者IDを解決する。
     * 明示的に指定されていればそれを使い、null/空欄の場合は
     * Spring Security の認証情報からログインユーザーIDを取得する。
     * それも取れない場合は "system" を返す。
     */
    private String resolveOperator(String operatorId) {
        if (operatorId != null && !operatorId.isBlank()) {
            return operatorId;
        }
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()
                && !"anonymousUser".equals(auth.getName())) {
            return auth.getName();
        }
        return "system";
    }
}
