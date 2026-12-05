package com.pme.facturation.service;

import com.pme.facturation.entity.Parametre;
import com.pme.facturation.repository.ParametreRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class ParametreService {

    private final ParametreRepository parametreRepository;

    @Value("${app.tva.taux-defaut:18.0}")
    private BigDecimal tvaDefautConfig;

    public ParametreService(ParametreRepository parametreRepository) {
        this.parametreRepository = parametreRepository;
    }

    public BigDecimal getTauxTva() {
        return parametreRepository.findByCle("TAUX_TVA")
                .map(Parametre::getValeurAsBigDecimal)
                .orElse(tvaDefautConfig);
    }

    @Transactional
    public void setTauxTva(BigDecimal taux) {
        Parametre p = parametreRepository.findByCle("TAUX_TVA")
                .orElse(new Parametre("TAUX_TVA", taux.toString(), "Taux de TVA par défaut (%)"));
        p.setValeur(taux.toString());
        parametreRepository.save(p);
    }

    @Transactional
    public void initialiserSiNecessaire() {
        if (parametreRepository.findByCle("TAUX_TVA").isEmpty()) {
            parametreRepository.save(new Parametre("TAUX_TVA", tvaDefautConfig.toString(), "Taux de TVA par défaut (%)"));
        }
    }
}
