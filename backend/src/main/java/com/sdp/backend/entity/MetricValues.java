
package com.sdp.backend.entity;

import com.sdp.backend.dto.ml.SoftwareMetrics;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class MetricValues {

    @Column(nullable = false, updatable = false)
    private double wmc;

    @Column(nullable = false, updatable = false)
    private double dit;

    @Column(nullable = false, updatable = false)
    private double noc;

    @Column(nullable = false, updatable = false)
    private double cbo;

    @Column(nullable = false, updatable = false)
    private double rfc;

    @Column(nullable = false, updatable = false)
    private double lcom;

    @Column(nullable = false, updatable = false)
    private double ca;

    @Column(nullable = false, updatable = false)
    private double ce;

    @Column(nullable = false, updatable = false)
    private double npm;

    @Column(nullable = false, updatable = false)
    private double lcom3;

    @Column(nullable = false, updatable = false)
    private double loc;

    @Column(nullable = false, updatable = false)
    private double dam;

    @Column(nullable = false, updatable = false)
    private double moa;

    @Column(nullable = false, updatable = false)
    private double mfa;

    @Column(nullable = false, updatable = false)
    private double cam;

    @Column(nullable = false, updatable = false)
    private double ic;

    @Column(nullable = false, updatable = false)
    private double cbm;

    @Column(nullable = false, updatable = false)
    private double amc;

    @Column(
            name = "max_cc",
            nullable = false,
            updatable = false
    )
    private double maxCc;

    @Column(
            name = "avg_cc",
            nullable = false,
            updatable = false
    )
    private double avgCc;

    protected MetricValues() {
    }

    public MetricValues(SoftwareMetrics metrics) {

        this.wmc = metrics.wmc();
        this.dit = metrics.dit();
        this.noc = metrics.noc();
        this.cbo = metrics.cbo();
        this.rfc = metrics.rfc();
        this.lcom = metrics.lcom();
        this.ca = metrics.ca();
        this.ce = metrics.ce();
        this.npm = metrics.npm();
        this.lcom3 = metrics.lcom3();
        this.loc = metrics.loc();
        this.dam = metrics.dam();
        this.moa = metrics.moa();
        this.mfa = metrics.mfa();
        this.cam = metrics.cam();
        this.ic = metrics.ic();
        this.cbm = metrics.cbm();
        this.amc = metrics.amc();
        this.maxCc = metrics.max_cc();
        this.avgCc = metrics.avg_cc();
    }

    public SoftwareMetrics toSoftwareMetrics() {

        return new SoftwareMetrics(
                wmc,
                dit,
                noc,
                cbo,
                rfc,
                lcom,
                ca,
                ce,
                npm,
                lcom3,
                loc,
                dam,
                moa,
                mfa,
                cam,
                ic,
                cbm,
                amc,
                maxCc,
                avgCc
        );
    }
}
