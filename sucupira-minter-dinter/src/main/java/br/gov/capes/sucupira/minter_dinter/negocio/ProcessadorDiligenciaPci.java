package br.gov.capes.sucupira.minter_dinter.negocio;

import java.util.Date;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProReitor;
import br.gov.capes.sucupira.minter_dinter.dao.DiligenciaPciDao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaSituacaoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.DiligenciaPci;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorDiligenciaPci extends ProcessadorSucupira {
	
	@Inject
	private DiligenciaPciDao dao;
	
	@Inject
	private EnvioArquivoService service;

	@Inject
	private PropostaSituacaoMinterDinterDao propostaSituacaoDao;
	
	@EJB
	private ProcessadorPropostaMinterDinter processadorProposta;
	
	public void criarDiligencia(DiligenciaPci diligencia) throws DAOException {
		
		diligencia.setTpDiligencia(DiligenciaPci.DOCUMENTAL);
		diligencia.setDataCadastro(new Date());
		diligencia.setIdDocumento(null);
		
		dao.save(diligencia);
		
		String conteudo = "";
		String emailProReitor = "";
		String emailCoordenador = "";
		
		conteudo ="Prezado(a) Pró-reitor(a)/Coordenador(a) de programa,<br><br>" +
				  "O " + diligencia.getProposta().getTipo().getDenominacao() + " com as seguintes informações:<br><br>" +
				  "Número/Ano: <b>" + diligencia.getProposta().getNumeroAno() + "</b><br>" + 
				  "Calendário: <b>" + diligencia.getProposta().getCalendario().getDenominacao() + "</b><br>" +
				  "Programa: <b>" + diligencia.getProposta().getPrograma().getDescricao() + "</b><br>" +
				  "Coordenador(a): <b>" + (ValidatorUtil.isNotEmpty(diligencia.getProposta().getPrograma().getCoordenadorPrograma()) ? 
						  	diligencia.getProposta().getPrograma().getCoordenadorPrograma().getPessoa().getNmPessoa() : "-") + "</b><br><br>" +
				  "foi colocado em diligência documental e precisa de complementação de informações.<br><br>" +
				  "Para ter acesso à diligência, verifique diretamente na Plataforma Sucupira em:<br><br>" + 
				  "Portal do Coordenador de Programa >> Submissão >> Projetos de Cooperação entre Instituições >> Listar ou <br><br>" + 
				  "Portal da Instituição de Ensino >> Submissão >> Projetos de Cooperação entre Instituições >> Listar <br><br>" + 
				  "Além disto, o Pró-Reitor deverá homologar a resposta para envio à Capes.";

		ProReitor proReitor = getDao(ProReitorDao.class).findByIes(diligencia.getProposta().getIesPromotora().getId()) ;
		
		if(ValidatorUtil.isNotEmpty(proReitor)) {
			emailProReitor = getDao(CorreioEletronicoDao.class).findEmailPrincipal(proReitor.getPessoa().getId());
			enviarEmail(emailProReitor, "Projeto Minter/Dinter", conteudo);
		}
		
		if(ValidatorUtil.isNotEmpty(diligencia.getProposta().getPrograma().getCoordenadorPrograma())) {
			emailCoordenador = getDao(CorreioEletronicoDao.class).findEmailPrincipal(diligencia.getProposta().getPrograma().getCoordenadorPrograma().getPessoa().getId());
			enviarEmail(emailCoordenador, "Projeto Minter/Dinter", conteudo);
		}
	}
	
	public void responderDiligencia(DiligenciaPci diligencia, Arquivo arquivoDiligenciaDocumental, long moduloAtual) throws ArqException {
		
		if(ValidatorUtil.isNotEmpty(arquivoDiligenciaDocumental) && arquivoDiligenciaDocumental.getId() == 0)
			anexarDocumento(diligencia, arquivoDiligenciaDocumental);		
		else if(ValidatorUtil.isNotEmpty(diligencia.getIdDocumento()) && arquivoDiligenciaDocumental == null)
			diligencia.setIdDocumento(null);
			
		if(ValidatorUtil.isNotEmpty(diligencia.getJustificativaResposta()) && !diligencia.getJustificativaResposta().isEmpty()) {
			diligencia.getProposta().setJustificativa(diligencia.getJustificativaResposta());
		}
		
		dao.save(diligencia);
	}


	private void anexarDocumento(DiligenciaPci diligenciaPci, Arquivo arquivo) throws DAOException, ArqException{

		long idArquivo = service.inserirArquivo(arquivo, getUsuarioLogado().getPessoaFisica().getId(),
				getUsuarioLogado().getPessoaFisica().getNmPessoa(), arquivo.getTipo());

		diligenciaPci.setIdDocumento(idArquivo);
	}
	
	public void retornarDiligencia(DiligenciaPci diligencia) throws DAOException {
		dao.save(diligencia);
	}

}
