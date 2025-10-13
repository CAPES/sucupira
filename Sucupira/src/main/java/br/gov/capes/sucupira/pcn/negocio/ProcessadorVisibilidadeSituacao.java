package br.gov.capes.sucupira.pcn.negocio;

import java.util.List;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.pcn.dominio.CalendarioCursosNovos;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.dominio.VisibilidadeTipoSituacaoProposta;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável pelo processamento da visibilidade das situações de proposta de programa/curso
 * 
 * @author Alysson Lima
 *
 */

@Stateless
public class ProcessadorVisibilidadeSituacao extends ProcessadorSucupira {

	/**
	 * Realiza o update das informações de visibilidade dos tipos de proposta de programa
	 * 
	 * @param tipoSituacao
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void alterar(List<VisibilidadeTipoSituacaoProposta> tipoSituacao) throws DAOException, NegocioException{

		for(VisibilidadeTipoSituacaoProposta situacao: tipoSituacao){
			
			if (!situacao.isVisivel() && situacao.isDescricaoVisivel())
				throw new NegocioException("Não é possível deixa a descrição visível sem a situação está visível.");
			
			saveOrUpdate(situacao);
			
		}
	}

	public List<VisibilidadeTipoSituacaoProposta> igualarSituacoes(CalendarioCursosNovos calendarioEvento) throws DAOException {
		List<TipoSituacaoProposta> situacoes = getGenericDao().findAll(TipoSituacaoProposta.class,"nome","ASC");
		List<VisibilidadeTipoSituacaoProposta> visibilidades = getGenericDao().findByField(VisibilidadeTipoSituacaoProposta.class, "calendario.id", calendarioEvento.getId(), "tipo.nome", "ASC");
		
		if (ValidatorUtil.isNotEmpty(visibilidades)){
			for (VisibilidadeTipoSituacaoProposta v : visibilidades){
				
				if (!situacoes.contains(v.getTipo())){
					visibilidades.remove(v);
					remove(v);
				}
			}
			
			for (TipoSituacaoProposta tipo : situacoes){
				boolean existe = false;
				for(VisibilidadeTipoSituacaoProposta vis : visibilidades){
					if(vis.getTipo().getId() == tipo.getId()){
						existe = true;
						break;
					}
				}
				if (!existe){
					VisibilidadeTipoSituacaoProposta visi = new VisibilidadeTipoSituacaoProposta();
					visi.setCalendario(calendarioEvento);
					visi.setTipo(tipo);
					save(visi);
					visibilidades.add(visi);
				}
			}
		}
		
		return visibilidades;
	}
	
}