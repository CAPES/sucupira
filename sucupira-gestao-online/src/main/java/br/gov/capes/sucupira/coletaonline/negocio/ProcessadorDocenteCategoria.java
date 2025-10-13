package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.DocenteRelacionamentoCategoriaDao;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorDocenteCategoria extends ProcessadorSucupira {
	
	/** Responsável pelas consultas de categorias do docente */
	@Inject
	private DocenteRelacionamentoCategoriaDao daoDocenteCategoria;
	
	public void finalizarVigenciaRelacionamento(Programa programa, Date dataFimVinculo) throws DAOException {
		List<Long> idDocentes = daoDocenteCategoria.findAtivosByPrograma(programa.getId());
		if(ValidatorUtil.isNotEmpty(idDocentes))
			getGenericDao().updateField(DocenteRelacionamentoCategoria.class, idDocentes, "dtFim", dataFimVinculo);
	}

}