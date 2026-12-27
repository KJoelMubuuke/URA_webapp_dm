package org.ura.web.bean;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.ura.domain.model.DomainException;

/** Shows messages to the user without leaking technical details. */
final class Messages {

    private static final Logger LOG = LoggerFactory.getLogger(Messages.class);

    private Messages() {
    }

    static void info(String title, String detail) {
        add(FacesMessage.SEVERITY_INFO, title, detail);
    }

    static void error(String title, Exception e) {
        if (e instanceof DomainException) {
            add(FacesMessage.SEVERITY_ERROR, title, e.getMessage());
        } else {
            LOG.error(title, e);
            add(FacesMessage.SEVERITY_ERROR, title, "Something went wrong. Please try again later.");
        }
    }

    private static void add(FacesMessage.Severity severity, String title, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, title, detail));
    }
}
