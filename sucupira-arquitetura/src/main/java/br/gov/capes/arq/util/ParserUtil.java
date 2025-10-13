package br.gov.capes.arq.util;

import java.math.BigDecimal;
import java.sql.Clob;
import java.sql.SQLException;
import java.util.Date;

public class ParserUtil {

	public static String parseString(Object obj){
		if(obj == null)
			return null;
		
		if(obj instanceof String){
			return (String)obj;
		}else if(obj instanceof Character){
			return ((Character)obj).toString();
		}else if(obj instanceof Clob){
			Clob clob = (Clob) obj;
			try {
				return clob.getSubString(1, new Long(clob.length()).intValue() );
			} catch (SQLException e) {
				return null;
			}
		}
		
		return null;
	}
	
	public static Character parseCharacter(Object obj){
		if(obj == null){
			return null;
		}
		
		if(obj instanceof String){
			return ((String)obj).charAt(0);
		}else if(obj instanceof Character){
			return (Character)obj;
		}
		
		return new Character(' ');
	}
	
	public static Long parseLong(Object obj){
		if(obj != null){
			if(obj instanceof BigDecimal)
				return ((BigDecimal)obj).longValue();
			else
				return (Long)obj;
		}
		
		return new Long(0);
	}
	
	public static Short parseShort(Object obj){
		if(obj != null){
			if(obj instanceof BigDecimal)
				return ((BigDecimal)obj).shortValue();
			else
				return (Short)obj;
		}
		
		return (short)0;
	}
	
	public static Double parseDouble(Object obj){
		if(obj != null){
			if(obj instanceof BigDecimal)
				return ((BigDecimal)obj).doubleValue();
			else
				return (Double)obj;
		}
		
		return new Double(0);
	}
	
	public static Integer parseInteger(Object obj){
		if(obj != null){
			if(obj instanceof BigDecimal)
				return ((BigDecimal)obj).intValue();
			else if(obj instanceof Long)
				return ((Long)obj).intValue();
			else
				return (Integer)obj;
		}
		
		return new Integer(0);
	}
	
	public static Date parseDate(Object obj){
		return obj != null ? ((Date)obj) : null;
	}
	
	public static Boolean parseBoolean(Object obj){
		if(obj != null){
			if(obj instanceof Number)
				return obj.toString().equals("1") ? true : false;
			else
				return (Boolean)obj;
		}
		
		return false;
	}
	
}
