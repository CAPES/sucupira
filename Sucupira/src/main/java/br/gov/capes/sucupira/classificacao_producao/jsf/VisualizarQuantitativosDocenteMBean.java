package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.eleicao.dao.EventoIndicacaoDao;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueDocenteDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoAno;
import br.gov.capes.sucupira.classificacao_producao.dto.DocenteQuantitativoDto;
import br.gov.capes.sucupira.classificacao_producao.dto.IndicacaoDestaqueDocenteDto;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddDocenteDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@RequestScoped
public class VisualizarQuantitativosDocenteMBean extends SucupiraMBean<IndicacaoDestaqueDocenteDto>{

	
	@Inject
	AddDocenteDao daoDocente;
	
	@Inject
	IndicacaoDestaqueDocenteDao daoIndicacao;
	
	@Inject
	EventoIndicacaoDao daoEvento;
	
	@Inject
	private PortalColetaOnlineMBean portalColetaMBean;
	
	private Map<Long, List<Integer>> quantitativos;
	
	private List<DocenteQuantitativoDto> docentes;
	
	public void visualizarQuantitativos() {
		long idEvento = getParameterLong("idEvento");
		long idPrograma = getParameterLong("idPrograma");
		long idIes = getParameterLong("idIes");
		
		idIes = portalColetaMBean.getProgramaIes().getPrincipal() ? 0 : idIes;
		
		List<EventoIndicacaoAno> anos = daoEvento.findByField(EventoIndicacaoAno.class, "evento.id", idEvento);
		List<Integer> anosBase = new ArrayList<Integer>();
		
		for(EventoIndicacaoAno eia: anos) {
			anosBase.add(eia.getAnoBase());
		}

		quantitativos = daoIndicacao.findQuantitativoDocentes(idEvento, idPrograma, 0);
		Map<Long, Integer> destacados = daoIndicacao.findQuantitativoDestacado(idPrograma, 0, idEvento, 0);
		
		List<AddDocente> addDocentes = daoDocente.findByProgramaInstituicaoAnoBase(idPrograma, idIes, anosBase, !portalColetaMBean.getProgramaIes().getPrincipal(), null);
		List<Long> idsDocentes = new ArrayList<Long>();
		List<Docente> docentesCombo = new ArrayList<Docente>();
		if(ValidatorUtil.isNotEmpty(addDocentes)) {
			for(AddDocente add: addDocentes) {
				if (ValidatorUtil.isNotEmpty(add.getIdDocente())) {
					Docente d = new Docente();
					d.setId(add.getIdDocente());
					d.setNome(add.getNome());
					if(!docentesCombo.contains(d)) {
						docentesCombo.add(d);
					}
					if(!idsDocentes.contains(d.getId())) {
						idsDocentes.add(d.getId());
					}
				}
			}
			
			Collections.sort(docentesCombo, new Comparator<Docente>() {

				@Override
				public int compare(Docente o1, Docente o2) {
					return o1.getNome().compareTo(o2.getNome());
				}
			});
		}
		
		docentes = new ArrayList<DocenteQuantitativoDto>();
		
		for(Docente dd: docentesCombo) {
			DocenteQuantitativoDto d = new DocenteQuantitativoDto();
			d.setId(dd.getId());
			d.setNome(dd.getNome());
			
			d.setAnos(quantitativos.get(d.getId()));
			d.setQuantidadeProducoesADestacar((d.getAnos()!=null && d.getAnos().size()>0)?d.getAnos().size():0);
			if(destacados!=null && destacados.size()>0) {
				Integer quantDestacados = destacados.get(d.getId());
				d.setQuantidadeProducoesDestacadas(quantDestacados!=null?quantDestacados:0);
			}	
			docentes.add(d);
		}
	}




	public Map<Long, List<Integer>> getQuantitativos() {
		return quantitativos;
	}




	public void setQuantitativos(Map<Long, List<Integer>> quantitativos) {
		this.quantitativos = quantitativos;
	}




	public List<DocenteQuantitativoDto> getDocentes() {
		return docentes;
	}




	public void setDocentes(List<DocenteQuantitativoDto> docentes) {
		this.docentes = docentes;
	}
}
