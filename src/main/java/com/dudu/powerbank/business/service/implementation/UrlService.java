package com.dudu.powerbank.business.service.implementation;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
@Slf4j
public class UrlService {

    /**
     * Obtiene la URL base del servidor donde se está ejecutando la aplicación
     * Ejemplo: http://localhost:9010/powerbank-protocol-v1
     * o https://api.midominio.com/powerbank-protocol-v1
     */
    public String getBaseUrl() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String scheme = request.getScheme();
                String serverName = request.getServerName();
                int serverPort = request.getServerPort();
                String contextPath = request.getContextPath();

                StringBuilder url = new StringBuilder();
                url.append(scheme).append("://").append(serverName);

                // Solo agregar puerto si no es el puerto por defecto
                if ((scheme.equals("http") && serverPort != 80) || 
                    (scheme.equals("https") && serverPort != 443)) {
                    url.append(":").append(serverPort);
                }

                url.append(contextPath);

                log.debug("Base URL generated: {}", url.toString());
                return url.toString();
            }
        } catch (Exception e) {
            log.warn("Could not get base URL from request context: {}", e.getMessage());
        }

        // Fallback a localhost si no hay contexto de request
        log.warn("Using fallback base URL: http://localhost:9010/powerbank-protocol-v1");
        return "http://localhost:9010/powerbank-protocol-v1";
    }

    /**
     * Obtiene la URL del frontend basándose en la URL del backend
     * Asume que el frontend está en el mismo dominio pero en puerto 3000
     */
    public String getFrontendUrl() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String scheme = request.getScheme();
                String serverName = request.getServerName();

                // Si es localhost, usar puerto 3000 para frontend
                if (serverName.equals("localhost") || serverName.equals("127.0.0.1")) {
                    return scheme + "://" + serverName + ":3000";
                }

                // Si es un dominio real, asumir que el frontend está en el mismo dominio
                return scheme + "://" + serverName;
            }
        } catch (Exception e) {
            log.warn("Could not get frontend URL from request context: {}", e.getMessage());
        }

        // Fallback
        return "http://localhost:3000";
    }
}
