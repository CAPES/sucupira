package br.gov.capes.sucupira.gestaoppg.jsf;

import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Schedule;
import javax.ejb.Singleton;
import javax.inject.Inject;

import br.gov.capes.arq.email.MailBody;
import br.gov.capes.arq.email.ServiceEmail;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.negocio.AcessoPermitido;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.PortariaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.ProReitor;
import br.gov.capes.sucupira.gestaoppg.dto.PortariaPerdaEficaciaDTO;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorScheduler;

@Singleton
public class EnvioEmailSituacaoPerdaEficaciaMBean extends ProcessadorScheduler {

    /** Responsável pelo envio de emails */
    @EJB
    protected ServiceEmail serviceEmail;
    @Inject
    CoordenadorProgramaDao coordenadorProgramaDao;
    @Inject
    ProReitorDao proReitorDao;

    List<PortariaPerdaEficaciaDTO> listPortarias;
    Integer periodo;

    String emailGestorDav;
    Integer periodoEnvioEMailNoveMeses;
    Integer periodoEnvioEMailDezMeses; // = Integer.parseInt(ParametroHelper.getInstance().getParametro(ParametrosGerais.ENVIO_EMAIL_DEZ_MESES));
    Integer periodoEnvioEMailOnzeMeses; // = Integer.parseInt(ParametroHelper.getInstance().getParametro(ParametrosGerais.ENVIO_EMAIL_ONZE_MESES));
    Integer periodoEnvioEMailUmaSemana; // = Integer.parseInt(ParametroHelper.getInstance().getParametro(ParametrosGerais.ENVIO_EMAIL_UMA_SEMANA));
    Integer periodoEnvioEmailQuatorzeMeses;
    Integer periodoEnvioEmailQuinzeMeses;
    Integer periodoEnvioEmailDezesseisMeses;

    Integer periodoEnvioEmailDezesseteMeses;

    /** Responsável pelo controle do mecanismo de paginação do relatório */
    private PaginacaoListagem paginacao;

    @AcessoPermitido
    protected void enviarEmail(String email, String assunto, String conteudo){
        if(ValidatorUtil.isEmpty(email) || ValidatorUtil.isEmpty(assunto) || ValidatorUtil.isEmpty(conteudo))
            return;

        MailBody mailBody = new MailBody();
        mailBody.setEmail(email);
        mailBody.setAssunto(assunto);
        mailBody.setMensagem(conteudo);

        serviceEmail.send(mailBody);
    }

    public static String montaConteudoEmail(String numeroAno, String nomeIes, String nomePrograma, String modalidadePrograma, String nivel, String nome){

        StringBuilder conteudoEmail = new StringBuilder();

        conteudoEmail.append("Prezado(a) "+ nome +"," +"<br>");

        conteudoEmail.append("A proposta de curso novo, com os seguintes dados: Número/Ano: "+ numeroAno +"<br>");
        conteudoEmail.append("Instituição de Ensino: "+ nomeIes +"<br>");
        conteudoEmail.append("Programa: "+ nomePrograma +"<br>");
        conteudoEmail.append("Modalidade do programa: " + modalidadePrograma +"<br>");
        conteudoEmail.append("Nível: "+ nivel +" do(s) curso(s) solicitado(s). " );
        conteudoEmail.append("ainda não tem data de início. Informamos que o prazo máximo para início das atividades é de dezoito meses após \n");
        conteudoEmail.append("a publicação do ato normativo com o reconhecimento do curso/programa, ");
        conteudoEmail.append("ou seja, dia <dia, mês e ano limite para início do curso>. Após este prazo, o(s) "+"<br>");
        conteudoEmail.append("curso(s)/programa entrará/entrarão em perda de eficácia, conforme legislação vigente."+"<br>");

        return conteudoEmail.toString();
    }

    @Schedule(hour="08", minute="00", persistent=false)
    public void EnviaEmailPerdaEficacia(){
    	
       periodo = getPeriodoEnvioEmailDezesseteMeses();
       listPortarias =  getDao(PortariaDao.class).findPortariasPerdaEficacia(periodo, true);
       if(!listPortarias.isEmpty())
             processaPortariasEEnviaEmail(listPortarias);
    	
        periodo = getPeriodoEnvioEmailDezesseisMeses();
        listPortarias =  getDao(PortariaDao.class).findPortariasPerdaEficacia(periodo, true);
        if(!listPortarias.isEmpty())
            processaPortariasEEnviaEmail(listPortarias);

        periodo = getPeriodoEnvioEmailQuinzeMeses();
        listPortarias =  getDao(PortariaDao.class).findPortariasPerdaEficacia(periodo, true);
        if(!listPortarias.isEmpty())
            processaPortariasEEnviaEmail(listPortarias);

        periodo = getPeriodoEnvioEmailQuatorzeMeses();
        listPortarias =  getDao(PortariaDao.class).findPortariasPerdaEficacia(periodo, true);
        if(!listPortarias.isEmpty())
            processaPortariasEEnviaEmail(listPortarias);

        periodo = getPeriodoEnvioEMailUmaSemana();
        listPortarias =  getDao(PortariaDao.class).findPortariasPerdaEficacia(periodo, false);
        if(!listPortarias.isEmpty())
            processaPortariasEEnviaEmail(listPortarias);

    }

    public void processaPortariasEEnviaEmail( List<PortariaPerdaEficaciaDTO> listPortarias){
        for (PortariaPerdaEficaciaDTO portaria : listPortarias ) {
            //Envia e-mail para o Coordenador de programa;
            List<CoordenadorPrograma> listCoordenadorPrograma = coordenadorProgramaDao.findGeral(portaria.getIdInstituicaoEnsino(), portaria.getIdPrograma(), null,null,null, false, null, null);
            for (CoordenadorPrograma coordPrograma : listCoordenadorPrograma ) {
                String conteudoEmail = montaConteudoEmail(portaria.getNumeroAno(), portaria.getNomeSigla(),
                        portaria.getDescricao(),portaria.getNmProgramaModalidade(), portaria.getNmNivelAcademico(), coordPrograma.getPessoa().getNmPessoa());

                enviarEmail(coordPrograma.getPessoa().getCorreioEletronico().getDsCorreioEletronico(), "Proposta em Situação de Perda de Eficácia: "+portaria.getNumeroAno(), conteudoEmail);

            }
            //envia e-mail para o Pró-Reitor
            ProReitor proReitor = proReitorDao.findByIes(portaria.getIdInstituicaoEnsino());
            for (CoordenadorPrograma coordPrograma : listCoordenadorPrograma ) {
                String conteudoEmail = montaConteudoEmail(portaria.getNumeroAno(), portaria.getNomeSigla(),
                        portaria.getDescricao(),portaria.getNmProgramaModalidade(), portaria.getNmNivelAcademico(), coordPrograma.getPessoa().getNmPessoa());

                enviarEmail(proReitor.getPessoa().getCorreioEletronico().getDsCorreioEletronico(), "Proposta em Situação de Perda de Eficácia: "+portaria.getNumeroAno(), conteudoEmail);

            }
            //envia e-mail para o Gestor DAV
            String conteudoEmail = montaConteudoEmail(portaria.getNumeroAno(), portaria.getNomeSigla(),
                    portaria.getDescricao(),portaria.getNmProgramaModalidade(), portaria.getNmNivelAcademico(), "Gestor DAV");

            enviarEmail(getEmailGestorDav(), "Proposta em Situação de Perda de Eficácia: "+portaria.getNumeroAno(), conteudoEmail);

        }

    }


    public List<PortariaPerdaEficaciaDTO> getListPortarias() {
        return listPortarias;
    }

    public void setListPortarias(List<PortariaPerdaEficaciaDTO> listPortarias) {
        this.listPortarias = listPortarias;
    }

    /**
     * Método responsável pela listagem
     *
     * @return
     */
    public PaginacaoListagem getPaginacao() {
        if(paginacao == null)
            paginacao = new PaginacaoListagem(1);
        return paginacao;
    }

    public void setPaginacao(PaginacaoListagem paginacao) {
        this.paginacao = paginacao;
    }

    public String getEmailGestorDav() {
        return ParametroHelper.getInstance().getParametro(ParametrosGerais.EMAIL_GESTORES_DAV);
    }

    public void setEmailGestorDav(String emailGestorDav) {
        this.emailGestorDav = emailGestorDav;
    }

    public Integer getPeriodoEnvioEMailNoveMeses() {
        return Integer.parseInt(ParametroHelper.getInstance().getParametro(ParametrosGerais.ENVIO_EMAIL_NOVE_MESES));
    }

    public void setPeriodoEnvioEMailNoveMeses(Integer periodoEnvioEMailNoveMeses) {
        this.periodoEnvioEMailNoveMeses = periodoEnvioEMailNoveMeses;
    }

    public Integer getPeriodoEnvioEMailDezMeses() {
        return Integer.parseInt(ParametroHelper.getInstance().getParametro(ParametrosGerais.ENVIO_EMAIL_DEZ_MESES));
    }

    public void setPeriodoEnvioEMailDezMeses(Integer periodoEnvioEMailDezMeses) {
        this.periodoEnvioEMailDezMeses = periodoEnvioEMailDezMeses;
    }

    public Integer getPeriodoEnvioEMailOnzeMeses() {
        return Integer.parseInt(ParametroHelper.getInstance().getParametro(ParametrosGerais.ENVIO_EMAIL_ONZE_MESES));
    }

    public void setPeriodoEnvioEMailOnzeMeses(Integer periodoEnvioEMailOnzeMeses) {
        this.periodoEnvioEMailOnzeMeses = periodoEnvioEMailOnzeMeses;
    }

    public Integer getPeriodoEnvioEMailUmaSemana() {
        return Integer.parseInt(ParametroHelper.getInstance().getParametro(ParametrosGerais.ENVIO_EMAIL_UMA_SEMANA));
    }

    public void setPeriodoEnvioEMailUmaSemana(Integer periodoEnvioEMailUmaSemana) {
        this.periodoEnvioEMailUmaSemana = periodoEnvioEMailUmaSemana;
    }


	public Integer getPeriodoEnvioEmailQuatorzeMeses() {
		return Integer.parseInt(ParametroHelper.getInstance().getParametro(ParametrosGerais.ENVIO_EMAIL_QUATORZE_MESES));
	}

	public void setPeriodoEnvioEmailQuatorzeMeses(Integer periodoEnvioEmailQuatorzeMeses) {
		this.periodoEnvioEmailQuatorzeMeses = periodoEnvioEmailQuatorzeMeses;
	}

	public Integer getPeriodoEnvioEmailQuinzeMeses() {
		return Integer.parseInt(ParametroHelper.getInstance().getParametro(ParametrosGerais.ENVIO_EMAIL_QUINZE_MESES));
	}

	public void setPeriodoEnvioEmailQuinzeMeses(Integer periodoEnvioEmailQuinzeMeses) {
		this.periodoEnvioEmailQuinzeMeses = periodoEnvioEmailQuinzeMeses;
	}

	public Integer getPeriodoEnvioEmailDezesseisMeses() {
		return Integer.parseInt(ParametroHelper.getInstance().getParametro(ParametrosGerais.ENVIO_EMAIL_DEZESSEIS_MESES));
	}

	public void setPeriodoEnvioEmailDezesseisMeses(Integer periodoEnvioEmailDezesseisMeses) {
		this.periodoEnvioEmailDezesseisMeses = periodoEnvioEmailDezesseisMeses;
	}
	
	public Integer getPeriodoEnvioEmailDezesseteMeses() {
		return Integer.parseInt(ParametroHelper.getInstance().getParametro(ParametrosGerais.ENVIO_EMAIL_DEZESSETE_MESES));
	}

	public void setPeriodoEnvioEmailDezesseteMeses(Integer periodoEnvioEmailDezesseteMeses) {
		this.periodoEnvioEmailDezesseteMeses = periodoEnvioEmailDezesseteMeses;
	}
}



