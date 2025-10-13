package br.gov.capes.sucupira.gestaoppg.dto;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import br.gov.capes.arq.util.ValidatorUtil;

public class RegimentoInternoProgramaDTO {

    private Long idRegimento;
    private String nmIes;
    private String sgIes;
    private String nmPrograma;
    private String cdPrograma;
    private Date dtCadastro;
    private  String dsCpfResponsavelCadastro;
    private  String nmArquivo;
    private boolean inAcumuloBolsa;
    private String nmResponsavelCadastro;
    private Date dtVigencia;
    private String vigencia;
    private Long idDocumento;
    private boolean isPrincipal;

    private String descricaoIes;
    private String descricaoPrograma;

    public Long getIdDocumento() {
        return idDocumento;
    }

    public void setIdDocumento(Long idDocumento) {
        this.idDocumento = idDocumento;
    }

    public String getVigencia() {
        return vigencia;
    }

    public void setVigencia(String vigencia) {
        this.vigencia = vigencia;
    }

    public Long getIdRegimento() {
        return idRegimento;
    }

    public void setIdRegimento(Long idRegimento) {
        this.idRegimento = idRegimento;
    }

    public String getSgIes() {
        return sgIes;
    }

    public void setSgIes(String sgIes) {
        this.sgIes = sgIes;
    }

    public String getNmPrograma() {
        return nmPrograma;
    }

    public void setNmPrograma(String nmPrograma) {
        this.nmPrograma = nmPrograma;
    }

    public String getCdPrograma() {
        return cdPrograma;
    }

    public void setCdPrograma(String cdPrograma) {
        this.cdPrograma = cdPrograma;
    }

    public Date getDtCadastro() {
        return dtCadastro;
    }

    public void setDtCadastro(Date dtCadastro) {
        this.dtCadastro = dtCadastro;
    }

    public String getNmArquivo() {
        return nmArquivo;
    }

    public void setNmArquivo(String nmArquivo) {
        this.nmArquivo = nmArquivo;
    }

    public boolean isInAcumuloBolsa() {
        return inAcumuloBolsa;
    }

    public void setInAcumuloBolsa(boolean inAcumuloBolsa) {
        this.inAcumuloBolsa = inAcumuloBolsa;
    }

    public String getNmResponsavelCadastro() {
        return nmResponsavelCadastro;
    }

    public void setNmResponsavelCadastro(String nmResponsavelCadastro) {
        this.nmResponsavelCadastro = nmResponsavelCadastro;
    }

    public Date getDtVigencia() {
        return dtVigencia;
    }

    public void setDtVigencia(Date dtVigencia) {
        this.dtVigencia = dtVigencia;
    }

    public String getNmIes() {
        return nmIes;
    }

    public void setNmIes(String nmIes) {
        this.nmIes = nmIes;
    }

    public String getDsCpfResponsavelCadastro() {
        return dsCpfResponsavelCadastro;
    }

    public void setDsCpfResponsavelCadastro(String dsCpfResponsavelCadastro) {
        this.dsCpfResponsavelCadastro = dsCpfResponsavelCadastro;
    }

    public Date dataFormatada(Date data){
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");

        Date dataCadastro = null;
        try {
            dataCadastro = sdf.parse(String.valueOf(data));

        } catch (ParseException e) {
            dataCadastro = null;
        }

        return dataCadastro;
    }

    public String getDescricaoIes(){
        String nomeSigla = "";
        if(!isEmpty(getNmIes()))
            nomeSigla += getNmIes();
        if(!isEmpty(getSgIes()))
            nomeSigla += " ("+getSgIes()+")";
        return nomeSigla;
    }

    public String getDescricaoPrograma() {

        if(  ValidatorUtil.isEmpty(getNmPrograma()) && ValidatorUtil.isEmpty(getCdPrograma()) ) {
            return "";
        }
        if( ! ValidatorUtil.isEmpty(getNmPrograma()) && ! ValidatorUtil.isEmpty(getCdPrograma()) ) {
            return getNmPrograma() + " (" + getCdPrograma() + ")";
        }

        if( ! ValidatorUtil.isEmpty(getNmPrograma())  ) {
            return getNmPrograma();
        }

        if( ! ValidatorUtil.isEmpty(getCdPrograma())  ) {
            return getCdPrograma();
        }

        return "";
    }

    public void setDescricaoIes(String descricaoIes) {
        this.descricaoIes = descricaoIes;
    }

    public void setDescricaoPrograma(String descricaoPrograma) {
        this.descricaoPrograma = descricaoPrograma;
    }

	public boolean isPrincipal() {
		return isPrincipal;
	}

	public void setPrincipal(boolean isPrincipal) {
		this.isPrincipal = isPrincipal;
	}
}
