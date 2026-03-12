
package com.vinsguru.externalservices.sec01.controller;

import com.vinsguru.externalservices.sec01.service.ProductService;
import com.vinsguru.externalservices.sec01.service.RatingService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import java.time.Duration;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping({"sec01"})
@Api(
        tags = {"sec01"}
)
public class ProductInformationProvider {
    private static final Logger log = LoggerFactory.getLogger(ProductInformationProvider.class);
    @Value("${delay.response:1000}")
    private Integer delay;
    @Autowired
    private ProductService sec01ProductService;
    @Autowired
    private RatingService sec01RatingService;

    @GetMapping(
            value = {"product/{id}"},
            produces = {"text/plain"}
    )
    @ApiOperation(
            value = "Product Service",
            notes = "Provides the product name for the given product id (up to product id 50). These are randomly generated when the app starts.\n"
    )
    public Mono<ResponseEntity<String>> getProduct(@PathVariable Integer id) {
        return id > 51 ? Mono.just(ResponseEntity.notFound().build()) : Mono.delay(Duration.ofMillis((long)this.delay)).then(Mono.justOrEmpty(this.sec01ProductService.getProduct(id))).map(ResponseEntity::ok).defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @GetMapping(
            value = {"rating/{id}"},
            produces = {"text/plain"}
    )
    @ApiOperation(
            value = "Rating Service",
            notes = "Provides the rating for the given product id (up to product id 50). These are randomly generated when the app starts.\n"
    )
    public Mono<ResponseEntity<String>> getReviews(@PathVariable Integer id) {
        return id > 50 ? Mono.just(ResponseEntity.notFound().build()) : Mono.delay(Duration.ofMillis((long)this.delay)).then(Mono.justOrEmpty(this.sec01RatingService.getRating(id))).filter(Objects::nonNull).map(Object::toString).map(ResponseEntity::ok).defaultIfEmpty(ResponseEntity.notFound().build());
    }
}
