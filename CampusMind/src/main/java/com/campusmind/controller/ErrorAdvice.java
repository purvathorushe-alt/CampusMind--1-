package com.campusmind.controller;

import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.TransactionException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.ModelAndView;

/** Friendly pages instead of stack traces. */
@ControllerAdvice
public class ErrorAdvice {

    @ExceptionHandler({DataAccessException.class, TransactionException.class})
    public ModelAndView database(Exception e) {
        LoggerFactory.getLogger(ErrorAdvice.class).error("Database error", e);
        return page("The database is not responding. Check that MySQL is running, then try again.",
                HttpStatus.SERVICE_UNAVAILABLE);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ModelAndView tooLarge() {
        return page("That file is larger than 20 MB. Upload a smaller PDF.", HttpStatus.CONTENT_TOO_LARGE);
    }

    private ModelAndView page(String message, HttpStatus status) {
        ModelAndView view = new ModelAndView("error");
        view.addObject("message", message);
        view.setStatus(status);
        return view;
    }
}
