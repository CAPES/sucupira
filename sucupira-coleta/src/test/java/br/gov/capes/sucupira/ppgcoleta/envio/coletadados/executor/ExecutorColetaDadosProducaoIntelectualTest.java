package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.junit.Before;
import org.junit.Test;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.componente.ComponenteFormulario;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItem;
import br.gov.capes.sucupira.coletaonline.dominio.NaturezaAtuacao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoDadoItemFormulario;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ValorItemFormularioProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDetalheProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;

/**
 * Realiza os testes unitários sobre o executor de coleta de dados {@link Producao}
 * @author Jusabe Samuel
 */
public class ExecutorColetaDadosProducaoIntelectualTest {

	private ExecutorColetaDadosProducaoIntelectual executor;
	
	@Before
	public void init(){
		executor = new ExecutorColetaDadosProducaoIntelectual();
	}
	
	@Test
	public void coletarProducao_Producao_CorrectMappingToAddProducao(){
		
		Producao producao = buildProducao();
		
		AddProducao addProducao = executor.coletarProducao(producao);
		
		assertEquals(producao.getInstituicaoEnsino().getId(), addProducao.getAddProgramaIes().getIdIes());
		assertEquals(producao.getId(), addProducao.getIdProducao());
		assertEquals(producao.getNome(), addProducao.getNome());
		assertEquals(producao.getDataProducao(), addProducao.getDataProducao());
		assertEquals(producao.isTrabalhoVinculado(), addProducao.isTrabalhoVinculado());
		assertEquals(producao.getTipo().getId(), addProducao.getIdTipoProducao());
		assertEquals(producao.getTipo().getNome(), addProducao.getTipoProducao());
		assertEquals(producao.getSubtipo().getId(), addProducao.getIdSubtipoProducao());
		assertEquals(producao.getSubtipo().getNome(), addProducao.getSubtipoProducao());
		assertEquals(producao.getFormulario().getId(), addProducao.getIdFormulario());
		assertEquals(producao.getFormulario().getNome(), addProducao.getNomeFormulario());
		assertFalse(addProducao.getOrienPrincipalPartBanca());
		
		assertEquals(producao.getProjeto().getId(), addProducao.getIdProjetoPesquisa());
		assertEquals(producao.getLinhaPesquisa().getId(), addProducao.getIdLinhaPesquisa());
		assertEquals(producao.getAreaConcentracao().getId(), addProducao.getIdAreaConcentracao());
		
	}
	
	@Test
	public void coletarAutorProducao_AutorProducao_CorrectMappingToAddAutorProducao(){
		
		Map<RelacionamentoPessoa, Docente> mapaDocente = ExecutorColetaDadosTestUtil.buildMapaDocente();
		Map<Pessoa, List<Discente>> mapaDiscente = ExecutorColetaDadosTestUtil.buildMapaDiscente();
		Map<RelacionamentoPessoa, ParticipanteProgramaIes> mapaParticipante = ExecutorColetaDadosTestUtil.buildMapaParticipante();
		Map<RelacionamentoPessoa, PosDoc> mapaPosDoc = ExecutorColetaDadosTestUtil.buildMapaPosDoc();
		List<AutorProducao> autores = buildAutores(mapaDocente, mapaDiscente, mapaParticipante);
		
		AddProducao addProducao = new AddProducao();
		
		List<AddAutorProducao> listaAddAutor = executor.coletarAutorProducao(mapaDocente, mapaParticipante, mapaDiscente, mapaPosDoc,null, autores, addProducao);
		
		for(int i=0; i<autores.size(); i++){
			
			AddAutorProducao addAutorProducao = listaAddAutor.get(i);
			AutorProducao autor = autores.get(i);
			
			assertSame(addProducao, addAutorProducao.getAddProducao());
			assertEquals(autor.getNumeroOrdem(), addAutorProducao.getNumeroOrdem());
			
			if(ValidatorUtil.isNotEmpty(autor.getRelacionamento())){
				
				if(autor.getRelacionamento().isDocente()){

					Docente docente = mapaDocente.get(autor.getRelacionamento());
					assertEquals(docente.getId(), addAutorProducao.getIdDocente());
					assertEquals(0, addAutorProducao.getIdDiscente());
					assertEquals(0, addAutorProducao.getIdParticipante());
					assertEquals(0, addAutorProducao.getIdPosDoc());
						
				}else if(autor.getRelacionamento().isDiscente()){

					Discente discente = mapaDiscente.get(autor.getPessoa()).get(0);
					assertEquals(discente.getId(), addAutorProducao.getIdDiscente());
					assertEquals(0, addAutorProducao.getIdDocente());
					assertEquals(0, addAutorProducao.getIdParticipante());
					assertEquals(0, addAutorProducao.getIdPosDoc());
				
				}else if(autor.getRelacionamento().isParticipanteExterno()) {

					ParticipanteProgramaIes participante = mapaParticipante.get(autor.getRelacionamento());
					assertEquals(participante.getId(), addAutorProducao.getIdParticipante());
					assertEquals(0, addAutorProducao.getIdDiscente());
					assertEquals(0, addAutorProducao.getIdDocente());
					assertEquals(0, addAutorProducao.getIdPosDoc());
				} else if (autor.getRelacionamento().isPosDoc()) {
					PosDoc posDoc = mapaPosDoc.get(autor.getRelacionamento());
					assertEquals(posDoc.getId(), addAutorProducao.getIdPosDoc());
					assertEquals(0, addAutorProducao.getIdDiscente());
					assertEquals(0, addAutorProducao.getIdDocente());
					assertEquals(0, addAutorProducao.getIdParticipante());
				}else{
					throw new AssertionError("Não achou discente, docente ou participante");
				}
			
			}else{
				
				assertEquals(autor.getNomeAutor(), addAutorProducao.getNomeAutor());
				assertEquals(autor.getNomeAbntAutor(), addAutorProducao.getAbreviatura());
				
				assertEquals((Long)autor.getAreaConhecimento().getId(), addAutorProducao.getIdAreaConhecimento());
				assertEquals(autor.getAreaConhecimento().getNome(), addAutorProducao.getNomeAreaConhecimento());

				assertEquals((Long)autor.getNaturezaAtuacao().getId(), addAutorProducao.getIdNaturezaAtuacao());
				assertEquals(autor.getNaturezaAtuacao().getDenominacao(), addAutorProducao.getNomeNaturezaAtuacao());
				
				assertEquals((Long)autor.getPais().getId(), addAutorProducao.getIdPais());
				assertEquals(autor.getPais().getNmPais(), addAutorProducao.getNomePais());
				
				if(ValidatorUtil.isEmpty(autor.getNomeAutor()) && ValidatorUtil.isEmpty(autor.getNomeAbntAutor())){
					throw new AssertionError("Autor sem os dados obrigatórios");
				}
			}
			
		}
		
	}

	@Test
	public void coletarDetalheProducao_ItemFormularioProducao_CorrectMappingToAddDetalheProducao(){
		
		AddProducao addProducao = new AddProducao();
		ComponenteFormulario componenteFormulario = new ComponenteFormulario();
		List<ItemFormularioProducao> listaItem = buildListaItemFormularioProducao();
		
		List<AddDetalheProducao> listaAddDetalhe = executor.coletarDetalheProducao(listaItem, addProducao);
		
		for(int i=0; i<listaItem.size(); i++){
			
			AddDetalheProducao addDetalheProducao = listaAddDetalhe.get(i);
			ItemFormularioProducao item = listaItem.get(i);
			
			assertSame(addProducao, addDetalheProducao.getAddProducao());
			assertEquals(item.getNumeroOrdem(), addDetalheProducao.getOrdemItem());
			assertEquals(item.getId(), addDetalheProducao.getIdItemFormulario());
			assertEquals(item.getLabel(), addDetalheProducao.getItemFormulario());
			assertEquals(item.getValorItem().getId(), addDetalheProducao.getIdValorItem());
			assertEquals(componenteFormulario.getValorOrDefault(item.getValorItem()), addDetalheProducao.getValorItem());
			assertEquals(item.getMascara(), addDetalheProducao.getMascara());
			
			assertEquals(item.getTipoDado().getId(), addDetalheProducao.getIdTipoDado());
			assertEquals(getIdLista(item), addDetalheProducao.getIdLista());
			assertEquals(item.getValorItem().getIdValorClasse(), addDetalheProducao.getIdValorLista());
			
			assertEquals(item.getTipoDado().getClasse(), addDetalheProducao.getClasse());
		}
		
	}
	
	private Long getIdLista(ItemFormularioProducao item){
		Long idLista = 0L;
		if(ValidatorUtil.isNotEmpty(item.getValorItem().getListaValorItem())){
			idLista = item.getValorItem().getListaValorItem().getId();
		}else if(ValidatorUtil.isEmpty(item.getListaValor())){
			idLista = item.getListaValor().getId();
		}
		return idLista;
	}
	
	/**
	 * Cria uma lista de {@link ItemFormularioProducao} com dados aleatórios
	 * @return
	 */
	private List<ItemFormularioProducao> buildListaItemFormularioProducao() {
		List<ItemFormularioProducao> listaItem = new ArrayList<>();
		
		for(int idTipoDadoItem : new int[]{1,2,3,4,5,6,7}){
			ItemFormularioProducao item = new ItemFormularioProducao();
			item.setId(idTipoDadoItem+9);
			item.setNumeroOrdem(idTipoDadoItem+10);
			item.setLabel("label "+idTipoDadoItem);
			item.setMascara(" mak "+idTipoDadoItem);
			
			item.setValorItem(new ValorItemFormularioProducao());
			item.getValorItem().setId(idTipoDadoItem+1);
			item.getValorItem().setIdValorClasse(idTipoDadoItem+50L);
			
			item.setTipoDado(new TipoDadoItemFormulario());
			item.getTipoDado().setId(idTipoDadoItem);
			item.getTipoDado().setClasse(" classe "+idTipoDadoItem);
			
			item.setListaValor(new ListaValorItem());
			item.getListaValor().setId(idTipoDadoItem+40);
		}
		
		return listaItem;
	}
	
	/**
	 * Cria uma lista de {@link AutorProducao} com dados aleatórios
	 * @param mapaDocente
	 * @param mapaDiscente
	 * @param mapaParticipante
	 * @return
	 */
	private List<AutorProducao> buildAutores(	Map<RelacionamentoPessoa, Docente> mapaDocente,
												Map<Pessoa, List<Discente>> mapaDiscente,
												Map<RelacionamentoPessoa, ParticipanteProgramaIes> mapaParticipante) {
		
		List<AutorProducao> autores = new ArrayList<>();
		
		for(Entry<RelacionamentoPessoa, Docente> entry : mapaDocente.entrySet()){
			AutorProducao membro = new AutorProducao();
			membro.setNumeroOrdem(1);
			membro.setRelacionamento(entry.getKey());
			autores.add(membro);
		}
		
		for(Entry<RelacionamentoPessoa, ParticipanteProgramaIes> entry : mapaParticipante.entrySet()){
			AutorProducao membro = new AutorProducao();
			membro.setNumeroOrdem(2);
			membro.setRelacionamento(entry.getKey());
			autores.add(membro);
		}
		
		for(Entry<Pessoa, List<Discente>> entry : mapaDiscente.entrySet()){
			AutorProducao membro = new AutorProducao();
			membro.setNumeroOrdem(3);
			membro.setRelacionamento(new RelacionamentoPessoa(1));
			membro.getRelacionamento().setTipoRelacionamento(new TipoRelacionamentoPessoa(TipoRelacionamentoPessoa.TIPO_DISCENCIA));
			membro.getRelacionamento().setSubPapel(new PapelPessoa(1));
			membro.getRelacionamento().getSubPapel().setPessoa(entry.getKey());
			autores.add(membro);
		}
		
		AutorProducao autorSemRel = new AutorProducao();
		autorSemRel.setNumeroOrdem(4);
		autorSemRel.setNomeAutor(" nome aut ");
		autorSemRel.setNomeAbntAutor(" abre autor ");
		
		autorSemRel.setAreaConhecimento(new AreaConhecimento(93));
		autorSemRel.getAreaConhecimento().setNome(" nome area ");
		
		autorSemRel.setNaturezaAtuacao(new NaturezaAtuacao(943));
		autorSemRel.getNaturezaAtuacao().setDenominacao(" x ");
		
		autorSemRel.setPais(new Pais(44));
		autorSemRel.getPais().setNmPais("Caboja");
		
		autores.add(autorSemRel);
		
		return autores;
	}

	/**
	 * Cria uma {@link Producao} com dados aleatórios
	 * @return
	 */
	private Producao buildProducao() {
		Producao producao = new Producao();
		
		producao.setId(45);
		producao.setNome(" nome producao ");
		producao.setDataProducao(new Date());
		producao.setTrabalhoVinculado(true);
		
		producao.setTipo(new TipoProducao(99));
		producao.getTipo().setNome(" nome tipo ");
		
		producao.setSubtipo(new SubtipoProducao(9345));
		producao.getSubtipo().setNome(" nome subtipo ");
		
		producao.setFormulario(new FormularioProducao());
		producao.getFormulario().setId(55);
		producao.getFormulario().setNome(" nome formulatio ");
		
		producao.setInstituicaoEnsino(new InstituicaoEnsino(849));
		
		return producao;
	}
	
}
