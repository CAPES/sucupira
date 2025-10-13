package br.gov.capes.sucupira.gestaoppg.jsf;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Schedule;
import javax.ejb.Singleton;
import javax.ejb.Startup;
import javax.inject.Inject;

import org.jboss.weld.context.bound.BoundSessionContext;

import br.gov.capes.arq.email.MailBody;
import br.gov.capes.arq.email.ServiceEmail;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.negocio.AcessoPermitido;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.curso.negocio.ProcessadorCurso;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorScheduler;
@Startup
@Singleton
public class EnvioEmailSuspensaoTemporariaMBean extends ProcessadorScheduler {

    /** Responsável pelo envio de emails */
    @EJB
    protected ServiceEmail serviceEmail;

    /** Responsável pela alteração automáitca do curso **/
    @EJB
    private ProcessadorCurso processadorCurso;

    @Inject
    CoordenadorProgramaDao coordenadorProgramaDao;

    @Inject
    protected ProgramaInstituicaoEnsinoDao programaInstituicaoEnsinoDao;

    @Inject
    CursoDao cursoDao;

    @Inject
    private BoundSessionContext sessionContext;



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

    public static String montaConteudoEmail(String descricaoPrograma, Date dataAlteracao){

        StringBuilder conteudoEmail = new StringBuilder();

        SimpleDateFormat formatador = new SimpleDateFormat("dd/MM/yyyy");
        String dataFormatada = formatador.format(dataAlteracao);

        conteudoEmail.append("Prezado(a) Coordenador de Programa,<br>");
        conteudoEmail.append("Informamos que o programa "+ descricaoPrograma +"  teve a situação alterada de 'Suspenso' para 'Em funcionamento' no dia " + dataFormatada +", conforme legislação vigente <br>" +
                "A partir desta data fica liberado o cadastro de novos discentes.<br>");


        return conteudoEmail.toString();
    }

    @Schedule(hour="08", minute="00", persistent=false)
    public void enviarEmailCancelamentoSuspensaoTemporaria() throws Exception {

        sessionContext.associate(new HashMap<String, Object>());
        sessionContext.activate();
        try {
            //Mestrado Profissional
            List<ProgramaInstituicaoEnsino> listaSuspensaoMestrado = getDao(ProgramaInstituicaoEnsinoDao.class).findBySuspensaoTemporaria(30, getPaginacao());
            for (ProgramaInstituicaoEnsino programa : listaSuspensaoMestrado) {
                alteraSitucaoCurso(programa, 7);
                String conteudoEmail = montaConteudoEmail(programa.getPrograma().getDescricao(), new Date());
                List<CoordenadorPrograma> listCoordenadorPrograma = coordenadorProgramaDao.findGeral(programa.getInstituicaoEnsino().getId(), programa.getPrograma().getId(), null,null,null, false, programa.getPrograma().getModalidade().getId(), null);
                for (CoordenadorPrograma coordPrograma : listCoordenadorPrograma ) {
                    enviarEmail(coordPrograma.getPessoa().getCorreioEletronico().getDsCorreioEletronico(), "Cancelamento de Suspensão Temporária", conteudoEmail);
                }
            }

            //Doutorado Profissional
            List<ProgramaInstituicaoEnsino> listaSuspensaoDoutorado = getDao(ProgramaInstituicaoEnsinoDao.class).findBySuspensaoTemporaria(31, getPaginacao());
            for (ProgramaInstituicaoEnsino programa : listaSuspensaoDoutorado) {
                alteraSitucaoCurso(programa, 7);
                String conteudoEmail = montaConteudoEmail(programa.getPrograma().getDescricao(), new Date());
                List<CoordenadorPrograma> listCoordenadorPrograma = coordenadorProgramaDao.findGeral(programa .getInstituicaoEnsino().getId(), programa.getPrograma().getId(), null,null,null, false, programa.getPrograma().getModalidade().getId(), null);
                for (CoordenadorPrograma coordPrograma : listCoordenadorPrograma ) {
                    enviarEmail(coordPrograma.getPessoa().getCorreioEletronico().getDsCorreioEletronico(), "Cancelamento de Suspensão Temporária", conteudoEmail);
                }
            }
        }catch (Exception e) {

            e.printStackTrace();
            throw new Exception(e);

        } finally {
           sessionContext.invalidate();
            sessionContext.deactivate();
        }
    }

    public void alteraSitucaoCurso(ProgramaInstituicaoEnsino programa, int tpSituacao) throws DAOException, NegocioException {
        List<Curso> listaCurso = cursoDao.findByProgramaESituacao(programa.getPrograma().getId());
        for (Curso curso : listaCurso ) {


            programa.getPrograma().getSituacaoPrograma().setTipoSituacao(new TipoSituacao(TipoSituacao.EM_FUNCIONAMENTO));
            curso.setSituacaoCurso(new SituacaoCurso());
            curso.getSituacaoCurso().setTipoSituacao(new TipoSituacao(TipoSituacao.EM_FUNCIONAMENTO));
            curso.setPrograma(programa.getPrograma());

            processadorCurso.cadastrar(curso);


        }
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

}
