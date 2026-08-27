package com.example.claims.resource;

import com.example.claims.dto.PageResult;
import com.example.claims.dto.Tariff;
import com.example.claims.dto.TariffCreateRequest;
import com.example.claims.dto.TariffUpdateRequest;
import com.example.claims.service.TariffService;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;

@Path("/api/v1/tariffs")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TariffResource {

    private final TariffService tariffService;

    public TariffResource(TariffService tariffService) {
        this.tariffService = tariffService;
    }

    @GET
    public PageResult<Tariff> listAll(@QueryParam("offset") @DefaultValue("0") int offset,
                                      @QueryParam("limit") @DefaultValue("25") int limit) {
        return PageResult.of(tariffService.findAll(), offset, limit);
    }

    @GET
    @Path("/{id}")
    public Tariff getById(@PathParam("id") String id) {
        return tariffService.findById(id);
    }

    @DELETE
    @Path("/{id}")
    public Response deleteById(@PathParam("id") String id) {
        tariffService.delete(id);
        return Response.noContent().build();
    }

    @POST
    public Response create(@Valid TariffCreateRequest request) {
        Tariff tariff = tariffService.create(request);
        return Response.created(URI.create("/api/v1/tariffs/" + tariff.id()))
                .entity(tariff)
                .build();
    }

    @PUT
    @Path("/{id}")
    public Tariff replace(@PathParam("id") String id, @Valid TariffUpdateRequest request) {
        return tariffService.replace(id, request);
    }
}
