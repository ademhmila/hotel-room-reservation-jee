package com.hotel.reservation.api;

import com.hotel.reservation.service.BookingException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Map;

@Provider
public class BookingExceptionMapper implements ExceptionMapper<BookingException> {

    @Override
    public Response toResponse(BookingException ex) {
        return Response.status(ex.getStatusCode())
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of("error", ex.getMessage()))
                .build();
    }
}