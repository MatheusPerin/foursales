package br.com.foursales.foursale_api.poduct.movement.models;

public interface ProductBalanceProjection {

    Long getProductId();
    String getProductName();
    Long getBalance();

}
