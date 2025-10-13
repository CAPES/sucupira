package br.gov.capes.corporativo.jsf;

import java.util.InputMismatchException;

import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.validator.FacesValidator;
import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.mensagem.MensagemUtil;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.service.ServicoPessoa;

@FacesValidator("cpfValidator")
public class CpfValidator implements Validator {
	
	/** Responsável pelas ações de gerenciamento de pessoa */
	@Inject
	protected ServicoPessoa servicoPessoa;
	
	@Inject
	protected PessoaDao pessoaDao;

	@Override
	public void validate(FacesContext faces, UIComponent comp, Object value) throws ValidatorException {
		String cpf = (String) value;
          
          if (value!= null && !value.equals(""))
               cpf = cpf.replaceAll("\\.", "").replaceAll("\\-", "");
          if(!cpf.equals("") && !isCPF(cpf)) {
        	  ListaMensagemUtil.addMensagemErro(String.format("%s: CPF inválido.", "CPF"));
        	  FacesMessage erro = MensagemUtil.criarMensagemErro("%s: CPF inválido.", "CPF");
        	  throw new ValidatorException(erro);	
          }
	}
	
	/**
	 * @param cpf
	 * @return
	 */
	private boolean validaPessoa(String cpf) {
		try {
			PessoaFisica p = pessoaDao.findPessoaByIdentificadorRegistrado(cpf, 1);
			if(p!=null) {
				return true;
			}
		} catch (DAOException e) {
			ListaMensagemUtil.addMensagemErro(String.format("%s: Falha na consulta do CPF.", "CPF"));
	      	FacesMessage erro = MensagemUtil.criarMensagemErro("%s: Falha na consulta do CPF.", "CPF");
	      	throw new ValidatorException(erro);
		}
		return false;
	}
	
	/**
	 * @param CPF
	 * @return
	 */
	public boolean isCPF(String CPF) {
         // considera-se erro CPF's formados por uma sequencia de numeros iguais
         if (CPF.equals("00000000000") ||
             CPF.equals("11111111111") ||
             CPF.equals("22222222222") || CPF.equals("33333333333") ||
             CPF.equals("44444444444") || CPF.equals("55555555555") ||
             CPF.equals("66666666666") || CPF.equals("77777777777") ||
             CPF.equals("88888888888") || CPF.equals("99999999999") ||
             (CPF.length() != 11))
             return(false);

         char dig10, dig11;
         int sm, i, r, num, peso;

         // "try" - protege o codigo para eventuais erros de conversao de tipo (int)
         try {
         // Calculo do 1o. Digito Verificador
             sm = 0;
             peso = 10;
             for (i=0; i<9; i++) {
         // converte o i-esimo caractere do CPF em um numero:
         // por exemplo, transforma o caractere '0' no inteiro 0
         // (48 eh a posicao de '0' na tabela ASCII)
             num = (int)(CPF.charAt(i) - 48);
             sm = sm + (num * peso);
             peso = peso - 1;
             }

             r = 11 - (sm % 11);
             if ((r == 10) || (r == 11))
                 dig10 = '0';
             else dig10 = (char)(r + 48); // converte no respectivo caractere numerico

         // Calculo do 2o. Digito Verificador
             sm = 0;
             peso = 11;
             for(i=0; i<10; i++) {
             num = (int)(CPF.charAt(i) - 48);
             sm = sm + (num * peso);
             peso = peso - 1;
             }

             r = 11 - (sm % 11);
             if ((r == 10) || (r == 11))
                  dig11 = '0';
             else dig11 = (char)(r + 48);

         // Verifica se os digitos calculados conferem com os digitos informados.
             if ((dig10 == CPF.charAt(9)) && (dig11 == CPF.charAt(10)))
                  return(validaPessoa(CPF));
             else return(false);
                 } catch (InputMismatchException erro) {
                 return(false);
             }
         }
}
