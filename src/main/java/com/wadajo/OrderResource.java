package com.wadajo;

import com.wadajo.api.OrderRequest;
import com.wadajo.api.OrderResult;
import com.wadajo.api.OrderView;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/orders")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OrderResource {

    @POST
    @Transactional
    public Response placeOrder(OrderRequest request) {
        return switch (OrderOperations.placeOrder(request)) {
            case OrderResult.Success success ->
                Response.status(Response.Status.CREATED).entity(success).build();

            case OrderResult.OutOfStock outOfStock ->
                Response.status(Response.Status.CONFLICT).entity(outOfStock).build();

            case OrderResult.ProductNotFound notFound ->
                Response.status(Response.Status.NOT_FOUND).entity(notFound).build();

            case OrderResult.InvalidRequest invalid ->
                Response.status(Response.Status.BAD_REQUEST).entity(invalid).build();
        };
    }

    @GET
    public List<OrderView> listOrders() {
        return OrderOperations.getAllOrders();
    }
}