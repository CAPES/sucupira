package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;

import javax.annotation.PostConstruct;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteRelacionamentoCategoriaDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocVinculoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipacoesPessoaPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.PosDocVinculo;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorPosDoc;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@SucupiraScoped
public class VinculosConsultaGeralPosDocMBean extends SucupiraMBean<PosDoc>{
	
	private final static String TRANSACAO = "coletaOnline_posDoc_gerenciar";
	
	private static final String FORM_VINCULO = "/coleta_online/consultaGeralPosDoc/formVinculosConsultaGeralPosDoc";
	
	private static final String LISTAGEM = "/coleta_online/consultaGeralPosDoc/listaConsultaGeralPosDoc";
	    
    @Inject
    private PosDocVinculoDao posDocVinculoDao;

    @Inject
    private DiscenteDao discenteDao;

    @Inject
    private DocenteDao docenteDao;

    @Inject
    private ParticipanteExternoDao participanteExternoDao;

    @Inject
    private DocenteRelacionamentoCategoriaDao docenteRelacionamentoCategoriaDao;
    
    @Inject
    private ProcessadorPosDoc processador;
    
	
	@PostConstruct
    private void init() {
		
		Long idPosDoc = getParameterLong("idPosDoc");
        if (idPosDoc > 0) 
        	preAlterar(idPosDoc);
		
	}
	
	public String preAlterar(Long idPosDoc){
    	checkTransacao(TRANSACAO);

        getGenericDao().checkExitencia(PosDoc.class, idPosDoc);
        obj = getGenericDao().findByPrimaryKey(PosDoc.class, idPosDoc);
        obj.setParticipacoesPessoaPrograma(new ParticipacoesPessoaPrograma(obj.getPessoa().getId(), obj.getPrograma().getId(), obj.getRelacionamentoPessoa()));
        obj.setMapaMestradoDoutoradoPeriodos(discenteDao.findByPessoaPrograma(obj.getPessoa().getId(), obj.getPrograma().getId()));
        obj.getParticipacoesPessoaPrograma().setDocente(docenteDao.findApenasUm(obj.getParticipacoesPessoaPrograma().getIdPessoa(), obj.getParticipacoesPessoaPrograma().getIdPrograma()));
        if (ValidatorUtil.isNotEmpty(obj.getParticipacoesPessoaPrograma().getDocente()))
            docenteRelacionamentoCategoriaDao.fillCategorias(new ArrayList<Docente>(){{add(obj.getParticipacoesPessoaPrograma().getDocente());}}, 0, true);
        obj.getParticipacoesPessoaPrograma().setPartExterno(participanteExternoDao.findByPessoaProgramasAno(obj.getParticipacoesPessoaPrograma().getIdPessoa(), obj.getParticipacoesPessoaPrograma().getIdPrograma(), 0));
        
        obj.setVinculos(posDocVinculoDao.findVinculos(idPosDoc));
        obj.setVinculoAtual(posDocVinculoDao.findVinculoAtual(idPosDoc));
        
        return redirect(FORM_VINCULO);
    }
	
	public void adicionarVinculo() {
		
		obj.getVinculos().add(new PosDocVinculo());
	}
	
	public void removerVinculo(int index) {
		
		obj.getVinculos().remove(index);
	}
	
	private boolean validate() {
		
		erros = new ListaMensagens();
		
		for (PosDocVinculo vinculo : obj.getVinculos()) {
			
			ValidatorUtil.validateRequiredData(vinculo.getDataInicio(), "Início", erros);

			if (vinculo.getDataFim() != null) {
				ValidatorUtil.validateCampoDate(vinculo.getDataFim(), "Fim", erros);
				ValidatorUtil.validaOrdemTemporalDatas(vinculo.getDataInicio(), vinculo.getDataFim(), true, "Vínculo", erros);
			}
						
		}
		
		addMensagens(erros);
		
		return erros.isEmpty();
	}
	
	private String cadastrar() throws DAOException {
		
		if (!validate())
			return null;
		
		processador.atualizarVinculosSemValidacao(obj);
		
		addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Pós-Doc");
		
		return LISTAGEM;
	}

}
