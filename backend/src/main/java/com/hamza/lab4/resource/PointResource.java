package com.hamza.lab4.resource;

import com.hamza.lab4.model.Result;
import com.hamza.lab4.model.User;
import com.hamza.lab4.service.AreaCheckService;
import com.hamza.lab4.service.ResultService;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.time.LocalDateTime;
import java.util.List;

@Path("/points")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PointResource {

    @Inject
    private AreaCheckService areaCheckService;// To do the math

    @Inject
    private ResultService resultService;// To save/load from the database

    @GET
    public Response getPoints(@Context HttpServletRequest request) {
        User user = (User) request.getAttribute("user");
        List<Result> results = resultService.getUserResults(user);
        return Response.ok(results).build();
    }

    @POST
    public Response checkPoint(Result point, @Context HttpServletRequest request) {
        User user = (User) request.getAttribute("user");

        long startTime = System.nanoTime();
        boolean hit = areaCheckService.check(point.getX(), point.getY(), point.getR());
        long endTime = System.nanoTime();

        point.setHit(hit);
        point.setCheckTime(LocalDateTime.now());
        point.setExecutionTime(endTime - startTime);
        point.setUser(user);

        resultService.save(point);
        return Response.ok(point).build();
    }

    @DELETE
    public Response clearPoints(@Context HttpServletRequest request) {
        User user = (User) request.getAttribute("user");
        resultService.clearUserResults(user);
        return Response.ok().build();
    }
}
