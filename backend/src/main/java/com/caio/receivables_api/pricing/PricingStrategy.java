package com.caio.receivables_api.pricing;

import com.caio.receivables_api.model.enums.ReceivableType;

import java.math.BigDecimal;

//Interface "responsavel" por permitir o strategy.
//Ao inves de usar varios ifs ou switch em uma funcao para ela escolher o comportamento, essa decisao e delegada
//para outra classe que chama esse metodo generico, porem, passando uma classe que implementa os metodos dessa interface em comum.
public interface PricingStrategy {

    ReceivableType getType();

    BigDecimal getSpread();
}
