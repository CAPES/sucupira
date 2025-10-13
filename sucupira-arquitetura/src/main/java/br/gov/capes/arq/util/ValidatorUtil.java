package br.gov.capes.arq.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.validator.routines.UrlValidator;

import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.email.MailHelper;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;

/**
 * Classe utilitária para realizar algumas validações básicas.
 * 
 * @author Thalisson Muriel
 *
 */
public class ValidatorUtil {
	
	
	public static boolean validateRequiredFiltroBusca(Object obj, String campo, ListaMensagens lista) {
		return validate(MensagensArquitetura.CAMPO_FILTRO_BUSCA, obj, campo, lista);
	}
	
	public static boolean validateRequired(Object obj, String campo, ListaMensagens lista) {
		return validate(MensagensArquitetura.CAMPO_OBRIGATORIO, obj, campo, lista);
	}
	
	public static boolean validateRequiredFiltroBuscaAdd(Object obj, String campo, ListaMensagens lista) {
		return validate(MensagensArquitetura.CAMPO_FILTRO_BUSCA_ADD, obj, campo, lista);
	}
	
	public static boolean validateRequired(Object obj, ListaMensagens lista, String mensagem) {
		return validate(mensagem, obj, null, lista);
	}
	
	public static boolean validateRequiredData(Object obj, String campo, ListaMensagens lista) {
		return validate(MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA, obj, campo, lista);
	}
	
	public static boolean validateRequiredData(Object obj, ListaMensagens lista, String mensagem) {
		return validate(mensagem, obj, null, lista);
	}
	
	public static boolean validateTamanhoString(Object obj, String campo, ListaMensagens lista) {
		return validateMinjustificativa(MensagensArquitetura.CAMPO_JUSTIFICATIVA, obj, campo, lista);
	}
	
	/**
	 * Verifica se um determinado campo está NULO ou VAZIO
	 * 
	 * @param obj
	 * @param campo
	 * @param lista
	 */
	private static boolean validate(String mensagem,Object obj, String campo, ListaMensagens lista) {
		if(lista == null)
			lista = new ListaMensagens();
		
		int tamanhoInicial = lista.size();
		
		if(obj == null){
			lista.addErro(mensagem, campo);
		} else if(obj instanceof Number){
			if(isEmpty(obj))
				lista.addErro(mensagem, campo);
		} else if(obj instanceof Character){
			if(isEmpty((Character) obj)){
				lista.addErro(mensagem, campo);
			}
		} else if(obj instanceof String){
			if(isEmpty((String) obj)){
				lista.addErro(mensagem, campo);
			}
		} else if(obj instanceof PersistDB){
			if(((PersistDB) obj).getId() <= 0){
				lista.addErro(mensagem, campo);
			}
		}else if(obj instanceof Collection<?>){
			if(((Collection<?>) obj).isEmpty()){
				lista.addErro(mensagem, campo);
			}
		}else {
			if(isEmpty(obj.toString())){
				lista.addErro(mensagem, campo);
			}
		}
		
		return tamanhoInicial == lista.size();
	}
	
	/**
	 * Valida o campo de identificação
	 * 
	 * @param id
	 * @param campo
	 * @param lista
	 */
	public static boolean validateRequiredId(Long id, String campo, ListaMensagens lista) {
		if(lista == null)
			lista = new ListaMensagens();		
		
		int tamanhoInicial = lista.size();
		
		if(id == null || id == 0)
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, campo);
		
		return tamanhoInicial == lista.size();
	}
	
	/**
	 * Responsável por validar o campo de busca
	 * 
	 * @param id
	 * @param campo
	 * @param lista
	 */
	public static boolean validateRequiredIdCampoBusca(Long id, String campo, ListaMensagens lista) {
		if(lista == null)
			lista = new ListaMensagens();
		
		int tamanhoInicial = lista.size();
		
		if(id == null || id == 0)
			lista.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, campo);

		return tamanhoInicial == lista.size();
	}
	
	/**
	 * Verifica se a data informada é válida ou está null.
	 * 
	 * @param dataInformada
	 * @param campo
	 * @param lista
	 */
	public static boolean validateCampoDate(Date dataInformada, String campo, ListaMensagens lista) {
		if(lista == null)
			lista = new ListaMensagens();
		
		int tamanhoInicial = lista.size();
		
		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
		sdf.setLenient(false);
		Date data = null;
		
		try {
			data = sdf.parse("02/01/1900");
		} catch (ParseException e) {
			e.printStackTrace();
		}
		
		if(dataInformada == null)
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, campo);
		else if(dataInformada != null && dataInformada.before(data)){
			dataInformada = new Date();
			lista.addErro(MensagensArquitetura.DATA_INVALIDA, campo);
		}
		
		return tamanhoInicial == lista.size();
	}
	
	/**
	 * Verifica se a data informada é válida ou está null.
	 * 
	 * @param dataInformada
	 * @param campo
	 * @param lista
	 */
	public static boolean validaDate(Date dataInformada) {
		
		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
		sdf.setLenient(false);
		Date data = null;
		
		try {
			data = sdf.parse("02/01/1900");
		} catch (ParseException e) {
			e.printStackTrace();
		}
		
		if(dataInformada == null)
			return false;
		else if(dataInformada != null && dataInformada.before(data)){
			return false;
		}
		
		return true;
	}
	
	/**
	 * Verifica se uma String está NULA ou VAZIA
	 *
	 * @return
	 */
	public static final boolean isEmpty(String s) {
		return (s == null || s.equalsIgnoreCase("null") || s.trim().length() == 0);
	}
	
	/**
	 * Verifica se um Caractere está NULO ou VAZIO
	 *
	 * @return
	 */
	public static final boolean isEmpty(Character c) {
		return (c == null || c.equals(' ') || c.toString().trim().length() == 0);
	}
	
	/**
	 * Verifica se um determinado objeto está NULO ou VAZIO
	 * 
	 * @param o
	 * @return
	 */
	public static final boolean isEmpty(Object o) {
		if (o == null)
			return true;
		if (o instanceof String)
			return isEmpty( (String) o);
		if(o instanceof Character)
			return isEmpty( (Character) o);
		if (o instanceof Number) {
			Number i = (Number) o;
			
			if(i instanceof Double || i instanceof Float)
				return (i.floatValue() == 0);
			
			return (i.intValue() == 0);
		}
		if (o instanceof PersistDB)
			return ((PersistDB) o).getId() == 0;
		if (o instanceof Object[])
			return ((Object[]) o).length == 0;
		if (o instanceof int[])
			return ((int[]) o).length == 0;
		if (o instanceof long[])
			return ((long[]) o).length == 0;
		if (o instanceof Collection<?>)
			return ((Collection<?>) o).isEmpty();
		if (o instanceof Map<?, ?>)
			return ((Map<?, ?>) o).isEmpty();
		if (o instanceof List<?>)
			return ((List<?>) o).isEmpty();
		return false;
	}
	
	/**
	 * Verifica se um determinado objeto não está NULO ou VAZIO
	 * 
	 * @param o
	 * @return
	 */
	public static final boolean isNotEmpty(Object o){
		return !isEmpty(o);
	}
	
	public static final boolean  validateBoolean(String bool){		
		try{
			Boolean.valueOf(bool);
		} catch (Exception e) {
			return false;
		}		
		
		return true;
	}
	
	/**
	 * Valida se uma determinada data inicial é anterior a uma data final
	 *
	 * @param inicio
	 * @param fim
	 * @param considerarIguais. Caso TRUE: Considera inicio =< fim. Caso FALSE: Considera inicio < fim.
	 * @param campo
	 * @param lista
	 */
	public static boolean validaOrdemTemporalDatas(Date inicio, Date fim, boolean considerarIguais, String campo, ListaMensagens lista){
		if(lista == null)
			lista = new ListaMensagens();
		
		int tamanhoInicial = lista.size();
		
		if(inicio != null && fim != null){
			if(considerarIguais && inicio.getTime() > fim.getTime())
				lista.addErro(MensagensArquitetura.DATA_INICIAL_MENOR_FINAL, campo);
			else if(!considerarIguais && inicio.getTime() >= fim.getTime())
				lista.addErro(MensagensArquitetura.DATA_FINAL_POSTERIOR_INICIAL, campo);
		}
		
		return tamanhoInicial == lista.size();
	}
	
	public static boolean validaOrdemTemporal(Date inicio, Date fim, boolean considerarIguais, String campo, ListaMensagemNegocio lista){
		if(lista == null)
			lista = new ListaMensagemNegocio();
		
		int tamanhoInicial = lista.getMensagens().size();
		
		if(inicio != null && fim != null){
			if(considerarIguais && inicio.getTime() > fim.getTime())
				lista.addErro(MensagensArquitetura.DATA_INICIAL_MENOR_FINAL, campo);
			else if(!considerarIguais && inicio.getTime() >= fim.getTime())
				lista.addErro(MensagensArquitetura.DATA_FINAL_POSTERIOR_INICIAL, campo);
		}
		
		return tamanhoInicial == lista.getMensagens().size();
	}
	
	
	/**
	 * Valida se uma a data inicial da orientacao é anterior data de matricula
	 *
	 * @param inicio
	 * @param fim
	 * @param campo
	 * @param lista
	 */
	public static boolean validaOrdemDataMatricula(Date inicio, Date fim, String campo, ListaMensagens lista){
		if(lista == null)
			lista = new ListaMensagens();
		
		int tamanhoInicial = lista.size();
		
		if(inicio != null && fim != null){
			if(inicio.getTime() > fim.getTime())
				lista.addErro(MensagensArquitetura.DATA_INFORMADA_ANTERIOR_DATA_MATRICULA, campo);
			
		}
		
		return tamanhoInicial == lista.size();
	}
	
	/**

	 * Valida se uma determinada data inicial é anterior a uma data final.
	 *
	 * @param inicio
	 * @param fim
	 * @param considerarIguais. Caso TRUE: Considera inicio =< fim. Caso FALSE: Considera inicio < fim.
	 * @param campoOuMensagem
	 * @param msgPadrao
	 * @param lista
	 */
	public static boolean validaOrdemTemporalDatas(Date inicio, Date fim, boolean considerarIguais, String campoOuMensagem, boolean msgPadrao, ListaMensagens lista){
		
		int tamanhoInicial = lista.size();
		
		if(msgPadrao){
			validaOrdemTemporalDatas(inicio, fim, considerarIguais, campoOuMensagem, lista);
		
		}else if(inicio != null && fim != null){
			
			if(considerarIguais && inicio.getTime() > fim.getTime()){
				lista.addErro(campoOuMensagem);
			}else if(!considerarIguais && inicio.getTime() >= fim.getTime())
				lista.addErro(campoOuMensagem);
		}
		
		return tamanhoInicial == lista.size();
	}
	
	/**
	 * 
	 * Valida se ao menos uma data (Inicial ou Final) foi informada na consulta.
	 *
	 *
	 *
	 * @param inicio
	 * @param fim
	 * @param campo
	 * @param lista
	 */
	public static boolean validaDatasNoPeriodoInformado(Date inicio, Date fim, String campo, ListaMensagens lista){
		if(inicio == null && fim == null){
			lista.addErro(MensagensArquitetura.DATA_INICIAL_FINAL_INFORMADA, campo);
			return false;
		}
		return true;
	}
	
	/**
	 * Valida se uma determinada data informada é posterior a data atual
	 *
	 * @param data
	 * @param campo
	 * @param lista
	 */
	public static boolean validaDataMaiorDataAtual(Date data, String campo, ListaMensagens lista){
		if(lista == null){
			lista = new ListaMensagens();
		}
		int tamanhoInicial = lista.size();
		if(data != null){
			Date dataAtual = CalendarUtil.descartarHoras(new Date());
			if(data.after(dataAtual))
				lista.addErro(MensagensArquitetura.DATA_INFORMADA_MAIOR_DATA_ATUAL, campo);
		}
		return tamanhoInicial == lista.size();
	}
	
	/**
	 * Valida se uma determinada data informada é anterior a data atual
	 *
	 * @param data
	 * @param campo
	 * @param lista
	 */
	public static boolean validaDataAnteriorDataAtual(Date data, String campo, ListaMensagens lista){
		if(lista == null){
			lista = new ListaMensagens();
		}
		int tamanhoInicial = lista.size();
		if(data != null){
			Date dataAtual = CalendarUtil.descartarHoras(new Date());
			if(data.before(dataAtual))
				lista.addErro(MensagensArquitetura.DATA_INFORMADA_ANTERIOR_DATA_ATUAL, campo);
		}
		return tamanhoInicial == lista.size();
	}
	
	/**
	 * Responsável por validar um email
	 * 
	 * @param email
	 * @param lista
	 */
	public static boolean validateEmail(String email, ListaMensagens lista) {
		return validateEmail(email, null, lista);
	}
	
	/**
	 * Valida um email
	 * @param email
	 * @param campo
	 * @param lista
	 * @return
	 */
	public static boolean validateEmail(String email, String campo, ListaMensagens lista) {
		boolean match = isEmailValido(email);
		if(!match){
			if(isNotEmpty(campo)){
				lista.addErro(String.format("%s: "+MensagensArquitetura.EMAIL_INVALIDO, campo));
			}else{
				lista.addErro(MensagensArquitetura.EMAIL_INVALIDO);
			}
		}
		return match;
	}
	
	/**
	 * Responsável por validar uma URL
	 * 
	 * @param url
	 * @param lista
	 */
	public static boolean validateUrl(String url, ListaMensagens lista) {
		return validateUrl(url, null, lista);
	}
	
	
	/**
	 * Responsável por validar uma URL
	 * 
	 * @param url
	 * @param lista
	 */
	public static boolean validateUrl(String url, String campo, ListaMensagens lista) {
		if(isEmpty(url))
			return false;
		
		boolean match =  UrlValidator.getInstance().isValid(url);
		
		if(!match){
			if(isNotEmpty(campo)){
				lista.addErro(String.format("%s: "+MensagensArquitetura.URL_INVALIDA, campo));
			}else{
				lista.addErro(MensagensArquitetura.URL_INVALIDA);
			}
		}
		return match;
	}
	
	/**
	 * Responsável por validar a quantidade máxima de caracteres
	 * 
	 * @param string
	 * @param qtdMaxima
	 * @param campo
	 * @param lista
	 */
	public static boolean validateMaxCaracteres(String string, int qtdMaxima, String campo, ListaMensagens lista){
		if(!isEmpty(string) && ((string.replaceAll("\\n|\\r", "")).length() > qtdMaxima)){
			lista.addErro(MensagensArquitetura.LIMITE_MAXIMO_CARACTERES, campo, qtdMaxima);
			return false;
		}
		return true;
	}
	
	/**
	 * Responsável por validar a quantidade mínima de caracteres
	 * 
	 * @param string
	 * @param qtdMinima
	 * @param campo
	 * @param lista
	 */
	public static boolean validateMinCaracteres(String string, int qtdMinima, String campo, ListaMensagens lista){
		if(!isEmpty(string) && ((string.replaceAll("\\n|\\r", "")).length() < qtdMinima)){
			lista.addErro(MensagensArquitetura.LIMITE_MINIMO_CARACTERES, campo, qtdMinima);
			return false;
		}
		return true;
	}
	
	
	
	/**
	 * Responsável por validar a quantidade mínima de caracteres do campo justificativa
	 * 
	 * @param mensagem
	 * @param obj
	 * @param campo
	 * @param lista
	 */
	public static boolean validateMinjustificativa(String mensagem,Object obj, String campo, ListaMensagens lista){
		if(!isEmpty(obj) && ((((String) obj).replaceAll("\\n|\\r", "")).length() < 10)){
			lista.addErro(mensagem, campo);
			return true;
		}
		return false;
	}
	
	/**
	 * Responsável por validar o CNPJ
	 * 
	 * @param cnpj
	 * @param lista
	 */
	public static boolean validateCNPJ(String cnpj, ListaMensagens lista){
		int tamanhoInicial = lista.size();
		if(!isEmpty(cnpj)){
			String CNPJ = null;
			try {
				CNPJ = StringUtil.formataCpfCnpj(cnpj);
				Long.parseLong(CNPJ);
				
				if(CNPJ.length() != 14)
					lista.addErro("O CNPJ informado é inválido.");
			} catch (Exception e) {
				lista.addErro("O CNPJ informado é inválido.");
			}
			
		}
		return tamanhoInicial == lista.size();
	}
	
	/**
	 * Responsável por validar o CPF
	 * 
	 * @param cpf
	 * @param lista
	 */
	public static boolean validateCPF(String cpf, ListaMensagens lista){
		int tamanhoInicial = lista.size();
		if(!isEmpty(cpf)){
			String CPF = null;
			try {
				CPF = StringUtil.formataCpfCnpj(cpf);
				Long.parseLong(CPF);
				
				if(CPF.length() != 11)
					lista.addErro("O CPF informado é inválido.");
			} catch (Exception e) {
				lista.addErro("O CPF informado é inválido.");
			}
		}
		return tamanhoInicial == lista.size();
	}
	
	/**
	 * Responsável por validar um número formatado
	 * 
	 * @param numero
	 * @param campo
	 * @param lista
	 */
	public static boolean validateNumeroInteiro(String numero, String campo, ListaMensagens lista){
		if(!isEmpty(numero)){
			try{
				Integer.valueOf(numero);
			} catch (NumberFormatException e) {
				lista.addErro(MensagensArquitetura.NUMERO_FORMATO_INVALIDO, campo, numero, lista);
				return false;
			}
		}
		return true;
	}
	
	/**
	 * Valida se um número é natural
	 * @param numero
	 * @param campo
	 * @param lista
	 * @return
	 */
	public static boolean validateNumeroNatural(Number numero, String campo, ListaMensagens lista){

		if(lista == null){
			lista = new ListaMensagens();
		}
		
		int tamAtual = lista.size();
		
		if(numero == null){
			lista.addErro(MensagensArquitetura.NUMERO_NATURAL_INVALIDO, campo);
		}else if(numero instanceof Integer){
			if(numero.intValue() < 0){
				lista.addErro(MensagensArquitetura.NUMERO_NATURAL_INVALIDO, campo);
			}
		}else if(numero.longValue() < 0){
			lista.addErro(MensagensArquitetura.NUMERO_NATURAL_INVALIDO, campo);
		}

		return tamAtual == lista.size();
	}
	
	/**
	 * Responsável por validar a data de forma convertida
	 * 
	 * @param data
	 * @param campo
	 * @param lista
	 */
	public static boolean validateFormatoData(String data, String campo, ListaMensagens lista){
		int tamanhoInicial = lista.size();
		if(!isEmpty(data)){			
			Pattern padraoAceitavel = Pattern.compile("^(0[1-9]|[12][0-9]|3[01])/(0[1-9]|1[012])/(\\d{4}?)$");			
			boolean erro = true;
			Matcher matcher = padraoAceitavel.matcher(data);
			if(matcher.find()){
				erro = false;
			}
			
			Date dataConvertida = null;
			
			try {
				SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
				sdf.setLenient(false);
				dataConvertida = sdf.parse(data);
			} catch (ParseException e) {
				erro = true;
			}
			
			if(dataConvertida == null || erro){			
				lista.addErro(campo+": Data com formato inválido");
			}
		}
		return tamanhoInicial == lista.size();
	}
	
	/**
	 * Responsável por verificar se existe concomitância
	 * de datas entre dois períodos informados
	 * 
	 * @param inicioPeriodo1
	 * @param fimPeriodo1
	 * @param inicioPeriodo2
	 * @param fimPeriodo2
	 */
	public static boolean existeConcomitancia(Date inicioPeriodo1, Date fimPeriodo1, Date inicioPeriodo2, Date fimPeriodo2){
		
		if(fimPeriodo1 == null && fimPeriodo2 == null)
			return true;
		else if(fimPeriodo1 == null)
			return CalendarUtil.isContidoPeriodo(inicioPeriodo1, inicioPeriodo2, fimPeriodo2) || inicioPeriodo1.before(inicioPeriodo2);
		else if(fimPeriodo2 == null)
			return CalendarUtil.isContidoPeriodo(inicioPeriodo2, inicioPeriodo1, fimPeriodo1) || inicioPeriodo2.before(inicioPeriodo1);
		
		return ( 
				 (
					CalendarUtil.isContidoPeriodo(inicioPeriodo1, inicioPeriodo2, fimPeriodo2) 
					|| 
					CalendarUtil.isContidoPeriodo(fimPeriodo1, inicioPeriodo2, fimPeriodo2) 
				 ) 
				 ||
				 ( 
					CalendarUtil.isContidoPeriodo(inicioPeriodo2, inicioPeriodo1, fimPeriodo1) 
					|| 
					CalendarUtil.isContidoPeriodo(fimPeriodo2, inicioPeriodo1, fimPeriodo1)
				 )
				
			   );
		
	}

	/**
	 * Responsável por validar as informações de horário
	 * 
	 * @param campo
	 * @param horaMinuto
	 * @param lista
	 */
	public static boolean validateCampoHoraMinuto (String campo, String horaMinuto,ListaMensagens lista){
		int tamanhoInicial = lista.size();
		if (isEmpty(horaMinuto))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,campo);
		else {
			if (horaMinuto.length() == 5) {
				String[] str = horaMinuto.split(":");
				if (str.length > 2 || str.length <= 1)
					lista.addErro(campo+": Horas e/ou minutos em formato inválido. Exemplo de formato válido: 23:59.");
				else{
					int horas = Integer.parseInt(str[0]);
					int minutos = Integer.parseInt(str[1]);
					
					if (horas < 0 || horas > 23)
						lista.addErro(campo+": Horas fora do intervalo válido (0-23 h).");
					else if (minutos < 0 || minutos > 59)
						lista.addErro(campo+": Minutos fora do intervalo válido (0-59 min).");
				}
			} else {
				lista.addErro(campo+": Horas e minutos em formato inválido. Exemplo de formato válido: 23:59.");
			}
				
		}
		return tamanhoInicial == lista.size();
	}

	/**
	 * Valida se as datas são concomitantes
	 * @param datas
	 * @param mensagem
	 * @param lista
	 * @return
	 */
	public static boolean validaDatasConcomitantes(List<Pair<Date, Date>> datas, String mensagem, ListaMensagens lista) {
		if(lista == null)
			lista = new ListaMensagens();
		
		int tamanhoInicial = lista.size();
		
		if(CalendarUtil.isConcomitante(datas))
			lista.addErro(mensagem);
		
		return lista.size() > tamanhoInicial;
	}

	/**
	 * Responsável por validar o CPF
	 * 
	 * @param cpf
	 */
	public static boolean isCpfValido(String cpf){
		if(!isEmpty(cpf)){
			String CPF = null;
			try {
				CPF = StringUtil.formataCpfCnpj(cpf);
				Long.parseLong(CPF);
				
				if(CPF.length() != 11)
					return false;
				
				return true;
			} catch (Exception e) {
				return false;
			}
		}
		return false;
	}
	
	/**
	 * Valida um email
	 * @param email
	 * @param campo
	 * @param lista
	 * @return
	 */
	public static boolean isEmailValido(String email) {
		return MailHelper.emailValido(email);
	}
	
	/**
	 * Valida se uma determinada data inicial é anterior a uma data final
	 *
	 * @param inicio
	 * @param fim
	 */
	public static boolean isObedeceOrdemTemporal(Date inicio, Date fim){
		
		if(inicio != null && fim != null)
			return (inicio.getTime() < fim.getTime());
		else
			return false;
	}

	public static boolean isORCIdValido(final String orcid) {
		if (orcid != null) {
			String orcidCheck = orcid.replaceAll("[^0-9Xx]", "").toUpperCase();
			if (!orcidCheck.matches("^[0-9]{15}[0-9X]$")) {
				return false;
			}
			
			String orcidDigit = orcidCheck.substring(15, 16);
			String orcidBase = orcidCheck.substring(0, 15);
			
			int total = 0; 
			for (int i = 0; i < orcidBase.length(); i++) { 
				int digit = Character.getNumericValue(orcidBase.charAt(i)); 
				total = (total + digit) * 2; 
			} 
			int remainder = total % 11; 
			int result = (12 - remainder) % 11;
			String resultDigit = result == 10 ? "X" : String.valueOf(result);
			return resultDigit.equals(orcidDigit); 
		} else { 
			return true;
		}
	}

	public static boolean isLatitudeValida(String latitude) {
		if (latitude != null) {
			if (latitude.matches("[0-9.\\- ]+")) {
				try {
					Double d = new Double(latitude.replaceAll(" ", ""));
					if (d >= -90d || d <= 90d) {
						return true;
					} else {
						return false;
					}
				} catch (Exception e) {
					return false;
				}
			} else {
				return false;
			}
		}
		return true;
	}
	
	public static boolean isLongitudeValida(String longitude) {
		if (longitude != null) {
			if (longitude.matches("[0-9.\\- ]+")) {
				try {
					Double d = new Double(longitude.replaceAll(" ", ""));
					if (d >= -180d || d <= 180d) {
						return true;
					} else {
						return false;
					}
				} catch (Exception e) {
					return false;
				}
			} else {
				return false;
			}
		}
		return true;
	}

	
}
