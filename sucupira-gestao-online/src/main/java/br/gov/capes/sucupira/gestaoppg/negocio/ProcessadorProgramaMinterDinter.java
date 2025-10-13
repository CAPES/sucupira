package br.gov.capes.sucupira.gestaoppg.negocio;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.AssociacaoDocenteMinterDinter;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorPessoa;
import br.gov.capes.sucupira.gestaoppg.dao.MinterDinterCoordenadorPromotorDao;
import br.gov.capes.sucupira.gestaoppg.dao.MinterDinterCoordenadorReceptorDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterCoordenadorPromotor;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterCoordenadorReceptor;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterDetalhamento;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterInstituicao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.validador.ProgramaMinterDinterValidador;

/**
 * Responsável por realizar as validações das regras de negócio 
 * dos Programas Interinstitucionais: Minter ou Dinter
 * 
 * @author Thalisson Muriel
 *
 */
/**
 * @author gabrielAR
 *
 */
@Stateless
public class ProcessadorProgramaMinterDinter extends ProcessadorPessoa {
	
	@Inject
	private ProgramaMinterDinterDao dao;
	
	/** Responsável pela inserção, remoção e recuperação de arquivos do banco de dados */
	@Inject
	private EnvioArquivoService service;
	
	@Inject
	private ServicoPessoa servicoPessoa;
	
	@Inject
	private ProgramaMinterDinterValidador validador;
	
	/**
	 * Método responsável por alterar os dados de programa Minter/Dinter
	 * 
	 * @param programa
	 * @throws ArqException 
	 */
	public void cadastrar(ProgramaMinterDinter programa) throws ArqException{
		validate(programa);

		MinterDinterDetalhamento detalhamento = programa.getDetalhamento();
		programa.setDetalhamento(null);
		save(programa);
		
		atualizaCoordenadorPromotor(programa);
		
		detalhamento.setMinterDinter(programa);
		save(detalhamento);
		programa.setDetalhamento(detalhamento);
		
		atualizaInstituicaoReceptora(programa);
		
		atualizaCoordenadorReceptor(programa);
		
		anexarArquivo(programa);
	}

	/**
	 * Método responsável por alterar os dados de programa Minter/Dinter
	 * 
	 * @param programa
	 * @throws ArqException 
	 */
	public void cadastroPorGestorDav(ProgramaMinterDinter obj) throws ArqException{
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getCodigoProposta(), "Número da Programa", lista);
		ValidatorUtil.validateMaxCaracteres(obj.getCodigoProposta(), 15, "Número da Programa", lista);
		
		ValidatorUtil.validateCampoDate(obj.getInicio(), "Início da Vigência", lista);
		
		if (ValidatorUtil.isNotEmpty(obj.getFim()))
			ValidatorUtil.validateCampoDate(obj.getFim(), "Fim da Vigência", lista);

		lista.addAll(validador.validaDadosDocumentos(obj));

		if (!lista.isEmpty())
			throw new NegocioException(lista);
		
		if (ValidatorUtil.isEmpty(obj.getDetalhamento()))
			obj.setDetalhamento(null);
		
		if (ValidatorUtil.isEmpty(obj.getCoordenadoresPromotor()))
			obj.setCoordenadoresPromotor(null);
		
		if (ValidatorUtil.isEmpty(obj.getInstituicoes()))
			obj.setInstituicoes(null);
		
		validateAssociacoesDocente(obj);
		
		getGenericDao().clearSession();
		
		save(obj);
		
		anexarArquivo(obj);
	}
	
	private void validateAssociacoesDocente(ProgramaMinterDinter obj) throws NegocioException{
		for (AssociacaoDocenteMinterDinter associacao : getGenericDao().findByField(AssociacaoDocenteMinterDinter.class, "programaMinterDinter.id", obj.getId())){
			if (associacao.getDataInicio().before(obj.getInicio()))
				throw new NegocioException("Não foi possível alterar o período, pois existe(m) docente(s) associado(s) ao programa com data de início anterior à data de início informada para o programa.");
			if (associacao.getDataFim() == null && obj.getFim() != null && associacao.getDataInicio().after(obj.getFim()))
				throw new NegocioException("Não foi possível alterar o período, pois existe(m) docente(s) associado(s) ao programa com data de início posterior à data de fim informada para o programa.");
			if (associacao.getDataFim() != null && obj.getFim() != null && associacao.getDataFim().after(obj.getFim()))
				throw new NegocioException("Não foi possível alterar o período, pois existe(m) docente(s) associado(s) ao programa com data de fim posterior à data de fim informada para o programa.");
		}
	}
	
	/**
	 * Método responsável por cadastras um programa minter/dinter a partir dos dados preenchidos na solicitação;
	 * 
	 * Obs.: Uso exclusivo da solicitação de programa Minter/Dinter/Turma Fora de Sede;
	 * @param programa
	 * @throws ArqException 
	 */
	public void cadastroPorSolicitacao(ProgramaMinterDinter programa) throws ArqException {
		validateParcial(programa);
		
		MinterDinterDetalhamento detalhamento = programa.getDetalhamento();
		programa.setDetalhamento(null);
		save(programa);
		
		atualizaCoordenadorPromotor(programa);
		
		detalhamento.setMinterDinter(programa);
		save(detalhamento);
		
		atualizaInstituicaoReceptora(programa);
		
		atualizaCoordenadorReceptor(programa);
		
		anexarArquivo(programa);
	}
	
	/**
	 * Responsável por validar as regras de negócio que envolve programas minter/dinter
	 * 
	 * @param programa
	 * @throws NegocioException
	 */
	private void validateParcial(ProgramaMinterDinter programa) throws NegocioException{
		ListaMensagens lista = validador.validaDadosProjetoMinterDinter(programa);
		
		lista.addAll(validador.validaDadosCoordenadorPromotor(programa.getCoordenadorAtual()));
		
		if (programa.getDetalhamento() != null) {
			ValidatorUtil.validateRequired(programa.getDetalhamento().getNumeroVagasPrevisto(), "Número de Vagas Previsto", lista);
			ValidatorUtil.validateRequired(programa.getDetalhamento().getMunicipio(), "Local de Execução do Programa", lista);
			
			//ValidatorUtil.validateCampoDate(programa.getDetalhamento().getInicioPrevisto(), "Data de Início Previsto", lista);
			ValidatorUtil.validateCampoDate(programa.getDetalhamento().getFimPrevisto(), "Data de Fim Previsto", lista);
			
			if (ValidatorUtil.isNotEmpty(programa.getDetalhamento().getInicioPrevisto()) && ValidatorUtil.isNotEmpty(programa.getDetalhamento().getFimPrevisto()))
				ValidatorUtil.validaOrdemTemporalDatas(programa.getDetalhamento().getInicioPrevisto(), programa.getDetalhamento().getFimPrevisto(), true, "Período de Vigência", lista);
		} else {
			lista.addErro("O detalhamento do Programa não foi preenchido.");
		}
		
		lista.addAll(validador.validaDadosInstituicaoReceptora(programa));
		lista.addAll(validador.validaDadosDocumentos(programa));
		if (!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
	private void atualizaInstituicaoReceptora(ProgramaMinterDinter programa) throws DAOException {
		for (MinterDinterInstituicao minterDinterIes : programa.getInstituicoes()) {
			if (minterDinterIes.getId() == 0) {
				minterDinterIes.setProgramaMinterDinter(programa);
				save(minterDinterIes);
			}
		}
	}

	private void atualizaCoordenadorReceptor(ProgramaMinterDinter programa) throws DAOException, NegocioException {
		List<MinterDinterCoordenadorReceptor> coordenadorAtualBD = getDao(MinterDinterCoordenadorReceptorDao.class).findAtualByMinterDinter(programa.getId());
		
		if (ValidatorUtil.isNotEmpty(coordenadorAtualBD)) {
			Map<MinterDinterInstituicao,MinterDinterCoordenadorReceptor> mapaCoordenadorAtual= new HashMap<>();
			for (MinterDinterCoordenadorReceptor coordBD : coordenadorAtualBD)
				mapaCoordenadorAtual.put(coordBD.getMinterDinterInstituicao(), coordBD);
			
			for (MinterDinterInstituicao minterDinterIes : programa.getInstituicoes()) {
				
				MinterDinterCoordenadorReceptor coordAtual = minterDinterIes.getCoordenadorAtual();
				if (mapaCoordenadorAtual.containsKey(minterDinterIes)) {
					MinterDinterCoordenadorReceptor coordAtualBD = mapaCoordenadorAtual.get(minterDinterIes);
					if (!coordAtualBD.getCoordenador().equals(coordAtual.getCoordenador())) {
						getGenericDao().updateField(MinterDinterCoordenadorReceptor.class, coordAtualBD.getId(), "fim", new Date());
						
						persisteCoordenadorReceptor(minterDinterIes, coordAtual);
					}
				} else {
					
					persisteCoordenadorReceptor(minterDinterIes, coordAtual);
				}
			}
		} else {
			for (MinterDinterInstituicao minterDinterIes : programa.getInstituicoes()) {
				
				MinterDinterCoordenadorReceptor coordAtual = minterDinterIes.getCoordenadorAtual();
				
				persisteCoordenadorReceptor(minterDinterIes, coordAtual);
			}
		}
	}

	private void persisteCoordenadorReceptor(MinterDinterInstituicao minterDinterIes,
			MinterDinterCoordenadorReceptor coordAtual) throws NegocioException, DAOException {
		if (coordAtual.getCoordenador().getId() == 0)
			cadastraPessoaCoordenadorReceptor(coordAtual);
		else {
			atualizarEmails(coordAtual.getCoordenador(), coordAtual.getCoordenador().getCorreioEletronico());
			
			List<NomeAbnt> abreviaturas = getDao(NomeAbntDao.class).findAllByPessoaFisica(coordAtual.getCoordenador().getId());
			
			novos : for (NomeAbnt abreviatura : coordAtual.getCoordenador().getNomesAbreviados()) {
				
				if (abreviatura.getId() == 0) {
					for (NomeAbnt abreviaturaBD :  abreviaturas) {
						if (abreviaturaBD.getNmAbreviadoAbnt().equalsIgnoreCase(abreviatura.getNmAbreviadoAbnt()))
							continue novos;
					}
					
					abreviatura.setPessoaFisica(coordAtual.getCoordenador());
					save(abreviatura);
				}
			}
		}
		
		coordAtual.setInicio(new Date());
		coordAtual.setFim(null);
		coordAtual.setMinterDinterInstituicao(minterDinterIes);
		save(coordAtual);
	}

	private void cadastraPessoaCoordenadorReceptor(MinterDinterCoordenadorReceptor coordAtual)
			throws NegocioException, DAOException {
		coordAtual.getCoordenador().setDsIdentificadorRegistrado(coordAtual.getCoordenador().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado());
		coordAtual.getCoordenador().setTipoIdentificador(coordAtual.getCoordenador().getIdentificadorRegistrado().getTipoIdentificadorRegistrado());
		coordAtual.getCoordenador().setPaisExpedidor(coordAtual.getCoordenador().getIdentificadorRegistrado().getPaisExpedidor());

		coordAtual.getCoordenador().getIdentificadorRegistrado().setUfOrgaoExpediror(null);
		coordAtual.getCoordenador().setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
		coordAtual.getCoordenador().getIdentificadoresRegistrados().add(coordAtual.getCoordenador().getIdentificadorRegistrado());
		
		atualizarEmails(coordAtual.getCoordenador(), coordAtual.getCoordenador().getCorreioEletronico());
		
		List<NomeAbnt> abreviaturas = coordAtual.getCoordenador().getNomesAbreviados();
		
		servicoPessoa.cadastrarPessoaFisica(coordAtual.getCoordenador(), getUsuarioLogado().getLogin());
		
		for (NomeAbnt abreviatura : abreviaturas) {
			abreviatura.setPessoaFisica(coordAtual.getCoordenador());
			abreviatura.setInPrincipal('S');
			save(abreviatura);
		}
	}

	private void atualizaCoordenadorPromotor(ProgramaMinterDinter programa) throws DAOException {
		MinterDinterCoordenadorPromotor coordenadorAtualBD = getDao(MinterDinterCoordenadorPromotorDao.class).findAtualByMinterDinter(programa.getId());
		
		MinterDinterCoordenadorPromotor coordenadorAtual = programa.getCoordenadorAtual();
		if (ValidatorUtil.isNotEmpty(coordenadorAtualBD)) {
			if (!coordenadorAtualBD.getCoordenador().equals(coordenadorAtual.getCoordenador())) {

			    getGenericDao().updateField(MinterDinterCoordenadorPromotor.class, coordenadorAtualBD.getId(), "fim", new Date());

                coordenadorAtual.setId(0);
				coordenadorAtual.setInicio(new Date());
				coordenadorAtual.setFim(null);
				coordenadorAtual.setMinterDinter(programa);
				save(coordenadorAtual);
			}
		} else {
			coordenadorAtual.setInicio(new Date());
			coordenadorAtual.setFim(null);
			coordenadorAtual.setMinterDinter(programa);
			save(coordenadorAtual);
		}
	}
	
	/**
	 * Responsável por validar as regras de negócio que envolve programas minter/dinter
	 * 
	 * @param programa
	 * @throws NegocioException
	 */
	public void validate(ProgramaMinterDinter programa) throws NegocioException{
		ListaMensagens lista = validador.validaDadosProjetoMinterDinter(programa);
		
		lista.addAll(validador.validaDadosCoordenadorPromotor(programa.getCoordenadorAtual()));
		lista.addAll(validador.validaDadosDetalhamento(programa.getDetalhamento()));
		lista.addAll(validador.validaDadosInstituicaoReceptora(programa));
		lista.addAll(validador.validaDadosDocumentos(programa));
		
		if (!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
	private void anexarArquivo(ProgramaMinterDinter programa) throws DAOException, ArqException{
		List<MinterDinterDocumento> documentoBD = getGenericDao().findByField(MinterDinterDocumento.class, "minterDinter.id", programa.getId());
		
		if (ValidatorUtil.isNotEmpty(programa.getDocumentos())) {
			
			/** Adiciona novos arquivos anexados */
			for (MinterDinterDocumento doc : programa.getDocumentos()) {
				if (doc.getId() == 0) {
					long idArquivo = service.inserirArquivo(doc.getArquivo(), getUsuarioLogado().getPessoaFisica().getId(), 
							getUsuarioLogado().getPessoaFisica().getNmPessoa(), TipoDocumento.DOC_MINTER_DINTER);
					
					doc.setIdDocumento(idArquivo);
					doc.setMinterDinter(programa);
					
					save(doc);
				}
			}
			
			/** Retira da base arquivos removidos */
			existente: for (MinterDinterDocumento docBD : documentoBD) {
				
				for (MinterDinterDocumento doc : programa.getDocumentos()) {
					if (doc.equals(docBD))
						continue existente;
				}
				
				remove(docBD);
			}
			
		} else if (ValidatorUtil.isNotEmpty(documentoBD)) {
			remove(documentoBD);
		}

	}
	
	/**
	 * @param pMinterDinter
	 * @throws NegocioException
	 * 
	 * Responsável por remover o Programa MInter/DInter
	 * @throws DAOException 
	 */
	public void remover(ProgramaMinterDinter pMinterDinter) throws NegocioException, DAOException{
		validateRemove(pMinterDinter);
		remove(pMinterDinter);
	}
	
	/**
	 * @param pMinterDinter
	 * @throws NegocioException
	 * 
	 * Responsável por verificar se nenhuma regra de negócio será quebrada na remoção.
	 */
	public void validateRemove(ProgramaMinterDinter pMinterDinter) throws NegocioException{
		ListaMensagemNegocio listaErro = new ListaMensagemNegocio();
		
		if (dao.temTurmaUsando(pMinterDinter.getId())){
			listaErro.addErro("Não é possível remover o Minter/Dinter, pois existe(m) turma(s) associada(s) em programa(s).");
		}
		
		if (dao.temDiscenteUsando(pMinterDinter.getId())){
			listaErro.addErro("Não é possível remover o Minter/Dinter, pois existe(m) discente(s) associado(s) em programa(s).");
		}
		
		if (dao.temDocenteUsando(pMinterDinter.getId())){
			listaErro.addErro("Não é possível remover o Minter/Dinter, pois existe(m) docente(s) associado(s) em programa(s).");
		}
		
		if(!listaErro.isEmpty())
			throw new NegocioException(listaErro);
	}

}
