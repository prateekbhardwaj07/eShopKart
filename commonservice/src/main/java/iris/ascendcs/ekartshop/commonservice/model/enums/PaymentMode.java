package iris.ascendcs.ekartshop.commonservice.model.enums;

import java.util.List;

public enum PaymentMode {
	DEPOSIT {
		@Override
		public List<PaymentKeys> getPaymentKeys() {
			return List.of(PaymentKeys.CUSTOMER_NAME);
		}
	}, CREDIT_CARD {
		@Override
		public List<PaymentKeys> getPaymentKeys() {
			// TODO Auto-generated method stub
			return List.of(PaymentKeys.CARD_HOLDER, PaymentKeys.CARD_NUMBER, PaymentKeys.CARD_EXPIRY_TS, 
							PaymentKeys.CARD_CVV, PaymentKeys.CARD_MERCHANT) ;
		}
	} , DEBIT_CARD {
		@Override
		public List<PaymentKeys> getPaymentKeys() {
			// TODO Auto-generated method stub
			return List.of(PaymentKeys.CARD_HOLDER, PaymentKeys.CARD_NUMBER, PaymentKeys.CARD_EXPIRY_TS, 
							PaymentKeys.CARD_CVV,  PaymentKeys.CARD_MERCHANT);
		}
	} , VOUCHER {
		@Override
		public List<PaymentKeys> getPaymentKeys() {
			// TODO Auto-generated method stub
			return List.of(PaymentKeys.VOUCHER_CODE);
		}
	} , NETBANKING {
		@Override
		public List<PaymentKeys> getPaymentKeys() {
			// TODO Auto-generated method stub
			return List.of(PaymentKeys.CUSTOMERID, PaymentKeys.BANK_ACCNUM, PaymentKeys.TXN_PIN);
		}
	} , EMI {
		@Override
		public List<PaymentKeys> getPaymentKeys() {
			// TODO Auto-generated method stub
			return List.of(PaymentKeys.CARD_HOLDER, PaymentKeys.CARD_NUMBER, PaymentKeys.CARD_EXPIRY_TS, 
					PaymentKeys.CARD_CVV,  PaymentKeys.CARD_MERCHANT, PaymentKeys.BANK_CHARGES, 
					PaymentKeys.INTEREST_RATE, PaymentKeys.DURATION);
		}
	} , WALLET {
		@Override
		public List<PaymentKeys> getPaymentKeys() {
			// TODO Auto-generated method stub
			return List.of(PaymentKeys.WALLET_ID, PaymentKeys.WALLET_PWD);
		}
	}, UPI {
		@Override
		public List<PaymentKeys> getPaymentKeys() {
			// TODO Auto-generated method stub
			return List.of(PaymentKeys.VPA);
		}
	};
	public abstract List<PaymentKeys> getPaymentKeys();
}
