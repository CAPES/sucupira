package br.gov.capes.sucupira.lattes.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.RequestScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.AutorProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.lattes.dao.AssociacaoPessoaDao;
import br.gov.capes.sucupira.lattes.dao.PessoaSemelhanteDao;
import br.gov.capes.sucupira.lattes.dao.PessoaSemelhanteDao_OLD;
import br.gov.capes.sucupira.lattes.dao.RelacionamentosAssociacoesDao;
import br.gov.capes.sucupira.lattes.dominio.AssociacaoPessoa;
import br.gov.capes.sucupira.lattes.dominio.AutorProducaoLattes;
import br.gov.capes.sucupira.lattes.dominio.ProducaoLattes;
import br.gov.capes.sucupira.lattes.dominio.RelacionamentoPessoaDto;
import br.gov.capes.sucupira.lattes.util.LattesUtil;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@RequestScoped
public class IdentificadorAssociacaoAutores extends SucupiraMBean<Docente>{
	
	private static final String SEM_CATEGORIA = "Sem categoria";
	
	public List<AssociacaoPessoa> identificar(ProducaoLattes producao, Docente docente, long idPrograma, long idIes) throws DAOException, ConfiguracaoAmbienteException{
		List<AssociacaoPessoa> autoresAssociados = new ArrayList<AssociacaoPessoa>();
		
		for(AutorProducaoLattes autorLattes: producao.getAutoresLattes()){
			if(autorLattes.getPessoa() == null)
				autorLattes.setPessoa(new PessoaFisica());
			
			if(autorLattes.getAutor().getRelacionamento() == null)
				autorLattes.getAutor().setRelacionamento(new RelacionamentoPessoa());
			
			if(autorLattes.getAutor().getRelacionamento().getTipoRelacionamento() == null)
				autorLattes.getAutor().getRelacionamento().setTipoRelacionamento(new TipoRelacionamentoPessoa());
			
			if(autorLattes.getAutor().getRelacionamento().getSubPapel() == null)
				autorLattes.getAutor().getRelacionamento().setSubPapel(new PapelPessoa());
			
			if(autorLattes.getAutor().getRelacionamento().getSubPapel().getTipoPapel() == null)
				autorLattes.getAutor().getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa());
			
			if(autorLattes.getAutor().getPessoa() == null)
				autorLattes.getAutor().setPessoa(new PessoaFisica());
			
			if(autorLattes.getAutor().getPessoaFisica() == null)
				autorLattes.getAutor().setPessoaFisica(new PessoaFisica());
		}
		
		if(producao.isJaImportada())
			identificaAutoresProducoesImportadas(producao, docente, idPrograma);
		else 
			identificaAutoresProducoesNaoImportadas(producao, docente, idPrograma, idIes, autoresAssociados);
		
		return autoresAssociados;
	}
	
	private void identificaAutoresProducoesNaoImportadas(ProducaoLattes producao, Docente docente, long idPrograma, long idIes, List<AssociacaoPessoa> autoresAssociados) throws DAOException, ConfiguracaoAmbienteException{
		List<AssociacaoPessoa> associacoesPessoaAtivas = new ArrayList<AssociacaoPessoa>();
		
		List<String> nomes = new ArrayList<String>();
		List<String> abreviaturas = new ArrayList<String>();
		List<Long> cnpqs = new ArrayList<Long>();
		
		for(AutorProducaoLattes autorLattes: producao.getAutoresLattes()){
			RelacionamentoPessoa pessoaSemelhante = getPessoaSemelhante(autorLattes.getNome(), autorLattes.getIdentificadorRegistrado(), autorLattes.getAbreviatura(), idPrograma, idIes, producao.getAno());
			if(ValidatorUtil.isNotEmpty(pessoaSemelhante)){
				autorLattes.setAssociado(true);
				autorLattes.setPessoa((PessoaFisica)pessoaSemelhante.getPessoa());
				autorLattes.getAutor().setRelacionamento(pessoaSemelhante);
				autorLattes.getPessoa().setCategoria(getCategoria(pessoaSemelhante));
			}else{
				pessoaSemelhante = getPessoaSemelhante(LattesUtil.getNomeFormatado(autorLattes.getNome()), autorLattes.getIdentificadorRegistrado(), autorLattes.getAbreviatura(), idPrograma, idIes, producao.getAno());
				if(ValidatorUtil.isNotEmpty(pessoaSemelhante)){
					autorLattes.setAssociado(true);
					autorLattes.setPessoa((PessoaFisica)pessoaSemelhante.getPessoa());
					autorLattes.getAutor().setRelacionamento(pessoaSemelhante);
					autorLattes.getPessoa().setCategoria(getCategoria(pessoaSemelhante));
				}
			}
		}
		
		findNomesAbreviaturasCnpqs(producao, nomes, abreviaturas, cnpqs);
		
		autoresAssociados = getAssociacoesPessoa(idPrograma, producao.getAno(), nomes, abreviaturas, cnpqs);
		
		associacoesPessoaAtivas.addAll(autoresAssociados);
		
		autoresAssociados.add(getAssociacaoDocenteSelecionado(docente));
		
		for(AutorProducaoLattes autor: producao.getAutoresLattes()){
			if(ValidatorUtil.isEmpty(autor.getPessoa())){
				for(AssociacaoPessoa associacao : autoresAssociados){
					if(isAutorSemelhante(autor, associacao)){
						autor.setAssociado(true);
						autor.setPessoa((PessoaFisica) associacao.getPessoa());
						autor.getAutor().setRelacionamento(associacao.getRelacionamento());
						autor.getAutor().setPessoa((PessoaFisica) associacao.getPessoa());
						break;
					}
				}
				
				if(!autor.isAssociado()){
					for(AssociacaoPessoa a : associacoesPessoaAtivas){
						if(isAutorSemelhante(autor, a)){
							autor.setAssociado(true);
							autor.setPessoa((PessoaFisica) a.getPessoa());
							autor.getAutor().setPessoa((PessoaFisica) a.getPessoa());
							break;
						}
					}
				}
			}
			
			if(autor.getPessoa() == null)
				autor.setPessoa(new PessoaFisica());
			
			autor.getPessoa().setCategoria(getCategoria(autor.getAutor().getRelacionamento()));
			
			if(autor.isAssociado() && autor.getPessoa().getCategoria() != null && autor.getPessoa().getCategoria().equals(SEM_CATEGORIA) && !isAutorDocenteSelecionado(autor, docente))
				autor.setPessoaForaPrograma(true);
		}
		
		for(AutorProducaoLattes autorLattes: producao.getAutoresLattes()) {
			if(!autorLattes.isAssociado() && autorLattes.getPessoa().getCategoria() != null && !isAutorDocenteSelecionado(autorLattes, docente)){
				autorLattes.getPessoa().setCategoria(new String());
				autorLattes.setCriarSemRelacionamento(true);
			}
		}
	}
	
	private void identificaAutoresProducoesImportadas(ProducaoLattes producao, Docente docente, long idPrograma) throws DAOException, ConfiguracaoAmbienteException{
		List<AutorProducao> autoresProducao = null;
		if(ValidatorUtil.isNotEmpty(producao.getCurriculoProducaoLattes()) && ValidatorUtil.isNotEmpty(producao.getCurriculoProducaoLattes().getProducao()))
			autoresProducao = getDao(AutorProducaoDao.class).findMapaPessoaAutorByProducao(producao.getCurriculoProducaoLattes().getProducao().getId());
		
		for(AutorProducaoLattes autorLattes: producao.getAutoresLattes()) {
			for(AutorProducao autorProducao: autoresProducao){
				if(autorLattes.getNumeroOrdem() == autorProducao.getNumeroOrdemLattes()){
					autorLattes.setAutor(autorProducao);
					
					autorLattes.setAssociado(true);
					autorLattes.getAutor().setId(0);
					
					autorLattes.setPessoa((PessoaFisica) autorProducao.getPessoa());
					autorLattes.getPessoa().setCategoria(getCategoria(autorProducao.getRelacionamento()));
					
					autorLattes.getAutor().setAreaConhecimento(autorProducao.getAreaConhecimento());
					autorLattes.getAutor().setNaturezaAtuacao(autorProducao.getNaturezaAtuacao());
					autorLattes.getAutor().setPais(autorProducao.getPais());
					
					break;
				}
			}
		}
	}
	
	private boolean isAutorSemelhante(AutorProducaoLattes autor, AssociacaoPessoa associacao){
		if(associacao == null || autor == null)
			return false;
		
		return (ValidatorUtil.isNotEmpty(autor.getPessoa()) && ValidatorUtil.isNotEmpty(associacao.getPessoa()) && autor.getPessoa().getId() == associacao.getPessoa().getId())
				|| (ValidatorUtil.isNotEmpty(associacao.getNumCNPQ()) && ValidatorUtil.isNotEmpty(autor.getCodigoLattes()) && associacao.getNumCNPQ() == Long.parseLong(autor.getCodigoLattes()))
				|| (autor.getNome() != null && LattesUtil.getNomeFormatado(associacao.getNomeAbreviatura()).equals(LattesUtil.getNomeFormatado(autor.getNome())) && associacao.getTipoDicionario() == AssociacaoPessoa.DICIONARIO_NOME)
				|| (autor.getAbreviatura() != null && LattesUtil.getAbreviaturaFormatada(associacao.getNomeAbreviatura()).equals(LattesUtil.getAbreviaturaFormatada(autor.getAbreviatura())) && associacao.getTipoDicionario() == AssociacaoPessoa.DICIONARIO_ABREVIATURA);
	}
	
	private RelacionamentoPessoa getPessoaSemelhante(String nome, String identificadorRegistrado, String abreviatura, long idPrograma, long idIes, long ano) throws DAOException, ConfiguracaoAmbienteException{
		List<RelacionamentoPessoaDto> pessoasSemelhante = new ArrayList<>();
		if (ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.CONSULTA_LATTES_OTIMIZADA)) {
			pessoasSemelhante = getDao(PessoaSemelhanteDao.class).findPessoasSemelhantes(
					nome,
					identificadorRegistrado,
					abreviatura,
					true,
					0,
					true, 
					idPrograma,
					null, 
					idIes,
					ano,
					getLimitacaoConsulta());
		} else {
			pessoasSemelhante = getDao(PessoaSemelhanteDao_OLD.class).findPessoasSemelhantes(
					nome,
					identificadorRegistrado,
					abreviatura,
					true,
					0,
					true, 
					idPrograma,
					null, 
					idIes,
					ano,
					getLimitacaoConsulta());
		}
		
		if(ValidatorUtil.isNotEmpty(pessoasSemelhante) && pessoasSemelhante.size() == 1)
			return pessoasSemelhante.get(0).dtoToDominio();
		
		return null;
	}
	
	private void findNomesAbreviaturasCnpqs(ProducaoLattes producao, List<String> nomes, List<String> abreviaturas, List<Long> cnpqs){
		for(AutorProducaoLattes a: producao.getAutoresLattes()){
			if(ValidatorUtil.isNotEmpty(a.getCodigoLattes()) && Long.parseLong(a.getCodigoLattes()) > 0)
				cnpqs.add(Long.parseLong(a.getCodigoLattes()));
			else if(ValidatorUtil.isNotEmpty(a.getNome()) && LattesUtil.isNomeCompleto(a.getNome())){
				nomes.add(a.getNome());
				nomes.add(LattesUtil.getNomeFormatado(a.getNome()));
			}
			else if(a.getAbreviatura() != null && ValidatorUtil.isNotEmpty(a.getAbreviatura())){
				abreviaturas.add(a.getAbreviatura());
				abreviaturas.add(LattesUtil.getAbreviaturaFormatada(a.getAbreviatura()));
			}
		}
	}
	
	private List<AssociacaoPessoa> getAssociacoesPessoa(Long idPrograma, int ano, List<String> nomes, List<String> abreviaturas, List<Long> cnpqs){
		List<AssociacaoPessoa> autoresAssociados = new ArrayList<AssociacaoPessoa>();
		
		List<AssociacaoPessoa> autoresAssociadosNoPrograma = getDao(AssociacaoPessoaDao.class).findAssociacaoPessoaAtivas(idPrograma, nomes, abreviaturas, cnpqs);
		
		if(ValidatorUtil.isNotEmpty(autoresAssociadosNoPrograma)){
			List<Long> idsRelalacionamentos = new ArrayList<Long>();
			
			for(AssociacaoPessoa a : autoresAssociadosNoPrograma)
				idsRelalacionamentos.add(a.getRelacionamento().getId());
			
			List<Long> idsRelalacionamentosAtivos = getDao(RelacionamentosAssociacoesDao.class).findIdsRelacionamentosAtivosNoPrograma(idPrograma, ano, idsRelalacionamentos);
			
			if(ValidatorUtil.isNotEmpty(idsRelalacionamentosAtivos)){
				for(AssociacaoPessoa a : autoresAssociadosNoPrograma){
					if(idsRelalacionamentosAtivos.contains(a.getRelacionamento().getId()))
						autoresAssociados.add(a);
				}
			}
		}
		
		return autoresAssociados;
	}
	
	private AssociacaoPessoa getAssociacaoDocenteSelecionado(Docente docente){
		// Adicionar docente selecionado na lista de associacoes
		AssociacaoPessoa associacaoDocente = new AssociacaoPessoa();
		
		if (ValidatorUtil.isNotEmpty(docente.getPessoa().getNmPessoa()) && LattesUtil.isNomeCompleto(docente.getPessoa().getNmPessoa())){
			associacaoDocente.setNomeAbreviatura(LattesUtil.getNomeFormatado(docente.getPessoa().getNmPessoa()));
			associacaoDocente.setTipoDicionario(AssociacaoPessoa.DICIONARIO_NOME);
			associacaoDocente.setPessoa(docente.getPessoa());
			associacaoDocente.setRelacionamento(docente.getRelacionamentoPessoa());
		} else if (ValidatorUtil.isNotEmpty(docente.getPessoa().getAbreviatura()) && LattesUtil.isNomeCompleto(docente.getPessoa().getAbreviatura().getNmAbreviadoAbnt())){
			associacaoDocente.setNomeAbreviatura(LattesUtil.getAbreviaturaFormatada(docente.getPessoa().getAbreviatura().getNmAbreviadoAbnt()));
			associacaoDocente.setTipoDicionario(AssociacaoPessoa.DICIONARIO_ABREVIATURA);
			associacaoDocente.setPessoa(docente.getPessoa());
			associacaoDocente.setRelacionamento(docente.getRelacionamentoPessoa());
		}
		
		return associacaoDocente;
	}
	
	public String getCategoria(RelacionamentoPessoa relacionamento){
		String categoria = SEM_CATEGORIA;
		
		if(relacionamento == null || relacionamento.getTipoRelacionamento() == null)
			return categoria;
		
		if(relacionamento.isDiscente())
			categoria = "Discente";
		else if(relacionamento.isDocente())
			categoria = "Docente";
		else if(relacionamento.isParticipanteExterno())
			categoria = "Participante Externo";
		else if(relacionamento.isPosDoc())
			categoria = "Pós-Doc";
		else if(relacionamento.isEgresso())
			categoria = "Egresso";
		
		return categoria;
	}
	
	public boolean isAutorDocenteSelecionado(AutorProducaoLattes a, Docente docente){
		if(docente.getPessoa().getId() == a.getPessoa().getId())
			return true;
		return false;
	}
	
}