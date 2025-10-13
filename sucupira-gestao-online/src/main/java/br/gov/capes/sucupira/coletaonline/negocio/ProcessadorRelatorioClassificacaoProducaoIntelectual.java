package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

import javax.ejb.AsyncResult;
import javax.ejb.Asynchronous;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.report.xls.XlsReportBuilder;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.relatorios.dao.RelatorioClassificacaoProducaoIntelectualDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.EventoClassificacaoProducaoIntelectualDto;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RelatorioClassificacaoProducaoIntelectualDto;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorRelatorioClassificacaoProducaoIntelectual extends ProcessadorSucupira {
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarXlsx(String cdPrograma) throws NegocioException {
		SucupiraTempFile xls = null;
		
		try {
			
// 12/11/24 - Comentado para verficação de teste de ambiente espelho produção.
//			RelatorioClassificacaoProducaoIntelectualDao dao = new RelatorioClassificacaoProducaoIntelectualDao();
//			
//			Map<EventoClassificacaoProducaoIntelectualDto, List<RelatorioClassificacaoProducaoIntelectualDto>> mapEventoproducoes = dao.findAllProducoesByPrograma(cdPrograma);
			Map<EventoClassificacaoProducaoIntelectualDto, List<RelatorioClassificacaoProducaoIntelectualDto>> mapEventoproducoes =
					getDao(RelatorioClassificacaoProducaoIntelectualDao.class).findAllProducoesByPrograma(cdPrograma);

			
			XlsReportBuilder builder = new XlsReportBuilder();
			
			for(EventoClassificacaoProducaoIntelectualDto evento : mapEventoproducoes.keySet()) {
				builder.addReport(evento.getNomeEvento(), new RelatorioClassificacaoProducao(mapEventoproducoes.get(evento), evento.getIdTpProducao(), evento.getIdSubTpProducao(), evento.getNomeEvento()));
			}
			
			xls = builder.finish();
		} catch (Exception e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro ao gerar o relatório do projeto. Tente novamente.",e);
		}
		
		return new AsyncResult<SucupiraTempFile>(xls);
	}

}


class RelatorioClassificacaoProducao extends AbstractXlsReportBuilder<RelatorioClassificacaoProducaoIntelectualDto> {
	
	private List<RelatorioClassificacaoProducaoIntelectualDto> dados;
	
	private Long idTipoProducao = 0L;
	private Long idSubTipoProducao = 0L;
	private String nmEvento;
	
	public RelatorioClassificacaoProducao(List<RelatorioClassificacaoProducaoIntelectualDto> dados, Long idTipoProducao, Long idSubTipoProducao, String evento) {
		this.dados = dados;
		this.idTipoProducao = idTipoProducao;
		this.idSubTipoProducao = idSubTipoProducao;
		this.nmEvento = evento;
	}

	@Override
	public void buildHeader() {
		List<Object> header = new ArrayList<Object>(
				Arrays.asList("Código do Programa", "Nome do Programa", "Sigla Instituição de Ensino", "Instituição de Ensino", "Ano base",
						"Nome da Produção", "Tipo da Produção", "Subtipo da Produção", "Glosa"));
			
		if(ValidatorUtil.isNotEmpty(idTipoProducao) && idTipoProducao == TipoProducao.TECNICA)
			header.add("Correspondência - PTT");
		else if(ValidatorUtil.isNotEmpty(idSubTipoProducao) && idSubTipoProducao == SubtipoProducao.TRABALHO_EM_ANAIS)
			header.add("Nome do Evento");
		else if(ValidatorUtil.isNotEmpty(idSubTipoProducao) && idSubTipoProducao == SubtipoProducao.ARTIGO_EM_PERIODICO) {
			header.add("ISSN");
			header.add("Título do Periódico");
		} else if(nmEvento.equalsIgnoreCase("NÃO CLASSIFICADO"))
			header.add("Correspondência - PTT");
			
		header.add("Autor(es) da produção");
		header.add("Estrato");
		header.add("Evento de Classificação");
		
		addRow(header);
		
	}

	@Override
	public void buildBody(ParametrosRelatorio parametros) {
		for(RelatorioClassificacaoProducaoIntelectualDto dto : dados) {
			List<Object> rows = new ArrayList<Object>(
					Arrays.asList(dto.getCdPrograma(), dto.getNomePrograma(), dto.getSgIes(), dto.getNomeIes(), dto.getAnoBase(), dto.getNomeProducao(), 
							dto.getNomeTpProducao(), dto.getNomeSubTpProducao(), dto.getInGlosa() ? "Sim" : "Não"));
			
			if(ValidatorUtil.isNotEmpty(idTipoProducao) && idTipoProducao == TipoProducao.TECNICA)
				rows.add(dto.getPttCorrespondencia());
			else if(ValidatorUtil.isNotEmpty(idSubTipoProducao) && idSubTipoProducao == SubtipoProducao.TRABALHO_EM_ANAIS)
				rows.add(dto.getEventoAnais());
			else if(ValidatorUtil.isNotEmpty(idSubTipoProducao) && idSubTipoProducao == SubtipoProducao.ARTIGO_EM_PERIODICO) {
				rows.add(dto.getCdIdentificadorVeiculo());
				rows.add(dto.getTituloPadronizado());
			} else if(nmEvento.equalsIgnoreCase("NÃO CLASSIFICADO"))
				rows.add(dto.getPttCorrespondencia());
			
			rows.add(dto.getNomeAutor());
			rows.add(dto.getEstrato());
			rows.add(dto.getNomeEventoClassificacao());
			
			addRow(rows);
		}
	}

	@Override
	public void buildRow(RelatorioClassificacaoProducaoIntelectualDto obj) {
		// TODO Auto-generated method stub
		
	}
	
	
}
