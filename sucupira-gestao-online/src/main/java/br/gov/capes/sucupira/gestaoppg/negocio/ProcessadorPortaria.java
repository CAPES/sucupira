package br.gov.capes.sucupira.gestaoppg.negocio;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.DetalhePortariaAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.PortariaAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.negocio.IProcessadorPortaria;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.DetalhePortariaDao;
import br.gov.capes.sucupira.gestaoppg.dao.PortariaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.DetalhePortaria;
import br.gov.capes.sucupira.gestaoppg.dominio.Portaria;
import br.gov.capes.sucupira.gestaoppg.helper.InicioFuncionamentoCursoHelper;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador que realiza as operações de persistência relativas a portaria
 * 
 * @author Jusabe Samuel
 *
 */
@Stateless
public class ProcessadorPortaria extends ProcessadorSucupira implements IProcessadorPortaria{
	
	/** Responsável pela inserção, remoção e recuperação de arquivos do banco de dados */
	@Inject
	private EnvioArquivoService service;
	
	@Inject
	private PortariaDao portariaDao;
	
	/**
	 * Salva ou atualiza os dados da portaria
	 * @param portaria
	 * @param detalhesRemovidos
	 * @throws ArqException 
	 * @throws Exception
	 */
	public void salvar(PortariaAdapter portaria, List<DetalhePortariaAdapter> detalhesRemovidosAdapter) throws DAOException, ArqException, NegocioException {
		validate((Portaria) portaria);
		
		anexarArquivo((Portaria) portaria);
		
		save(portaria);
		
		saveDetalhes((Portaria) portaria, detalhesRemovidosAdapter);
	}

	/**
	 * 
	 * @param portaria
	 * @param detalhesRemovidos
	 * @throws DAOException 
	 */
	private void saveDetalhes(Portaria portaria, List<DetalhePortariaAdapter> detalhesRemovidosAdapter) throws DAOException {
		List<DetalhePortaria> detalhesRemovidos = new ArrayList<DetalhePortaria>();
		for(DetalhePortariaAdapter d : detalhesRemovidosAdapter)
			detalhesRemovidos.add((DetalhePortaria) d);
		
		//Deleta os removidos
		if(!isEmpty(detalhesRemovidos)){
			for(DetalhePortaria d : detalhesRemovidos){
				if(d.getId() > 0)
					remove(d);
			}
			detalhesRemovidos = new ArrayList<DetalhePortaria>();
		}
		
		//Salva os novos detalhes
		for(DetalhePortaria d : portaria.getDetalhes()){
			if(d.getId() == 0){
				d.setPortaria(portaria);
				save(d);
			}
		}
	}

	/**
	 * Valida as regras de negócio da portaria
	 * @param portaria
	 * @throws NegocioException 
	 */
	private void validate(Portaria portaria) throws NegocioException {
		if(isNotEmpty(portaria.getNrPortaria()) && isNotEmpty(portaria.getDataPubicacao())){
			List<Portaria> portarias = portariaDao.findGeral(portaria.getAssuntoNormativo().getId(), portaria.getNrPortaria(), CalendarUtil.getAno(portaria.getDataPubicacao()));
			if(!portarias.isEmpty()){
				for(Portaria fromBanco : portarias){
					getGenericDao().detach(fromBanco);
					if(fromBanco.getId() != portaria.getId())
						throw new NegocioException("Já existe um ato normativo cadastrado com o mesmo assunto normativo, número e ano de publicação.");
				}
			}
		}
	}

	/**
	 * Responsável por salvar o anexo do arquivo
	 * @param portaria
	 * @throws DAOException
	 * @throws ArqException
	 */
	private void anexarArquivo(Portaria portaria) throws DAOException, ArqException{
		if (portaria.getIdDocumento() == null && portaria.getArquivo() != null && portaria.getArquivo().getId() <= 0){
			long idArquivo = service.inserirArquivo(portaria.getArquivo(), 
													getUsuarioLogado().getPessoaFisica().getId(), 
													getUsuarioLogado().getPessoaFisica().getNmPessoa(), 
													TipoDocumento.ATO_NORMATIVO);
			portaria.getArquivo().setId(idArquivo);
			portaria.setIdDocumento(idArquivo);
		}
	}

	/**
	 * Remove um detalhe de portaria
	 * @param portaria
	 * @throws DAOException 
	 */
	public void remover(PortariaAdapter portaria) throws DAOException {
		
		List<DetalhePortaria> detalhes = getDao(DetalhePortariaDao.class).findGeral(portaria.getId());
		for(DetalhePortaria d : detalhes)
			remove(d);
		
		remove(portaria);
	}
	
	public String verificarPortariaInicioCurso() throws DAOException{
		ParametroHelper parametro = ParametroHelper.getInstance();
		
		List<Curso> cursos = getDao(CursoDao.class).findByPrograma(getUsuarioLogado().getPrograma().getId());
		
		boolean existeCursoEmProjeto = false;
		
		for (Curso c : cursos) {
			if(c.getSituacaoCurso().getTipoSituacao().isEmProjeto()){
				existeCursoEmProjeto = true;
			}
		}
		
		if(existeCursoEmProjeto) {
			List<Portaria> portarias = portariaDao.findGeral(parametro.getParametroLong(ParametrosGerais.ID_ASSUNTO_NORMATIVO_INICIO_CURSO), getUsuarioLogado().getPrograma().getId());

			Portaria portaria = null;
			if(!portarias.isEmpty()){
				portaria = portarias.get(0);
			}
			
			if(isNotEmpty(portaria) && isNotEmpty(portaria.getDataPubicacao())) {
				int dias = InicioFuncionamentoCursoHelper.getDiasRestantesCadastro(portaria.getDataPubicacao());

				if(dias == 0)
					return "Hoje termina o prazo do cadastro de início de curso.";
				else if(dias == 1)
					return "Falta " + dias + " dia para terminar o prazo do cadastro de início de curso.";
				else if(dias > 1)
					return "Faltam " + dias + " dias para terminar o prazo do cadastro de início de curso.";
			}
		}
		
		return "";
	}
	
}