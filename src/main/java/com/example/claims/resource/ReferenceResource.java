package com.example.claims.resource;

import com.example.claims.dto.ReferenceItem;
import com.example.claims.service.ReferenceService;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/api/v1/reference")
@Produces(MediaType.APPLICATION_JSON)
public class ReferenceResource {

    private final ReferenceService referenceService;

    public ReferenceResource(ReferenceService referenceService) {
        this.referenceService = referenceService;
    }

    @GET
    @Path("/currencies")
    public List<ReferenceItem> currencies() {
        return referenceService.currencies();
    }

    @GET
    @Path("/claim-types")
    public List<ReferenceItem> claimTypes() {
        return referenceService.claimTypes();
    }

    @GET
    @Path("/regions")
    public List<ReferenceItem> regions() {
        return referenceService.regions();
    }
}
