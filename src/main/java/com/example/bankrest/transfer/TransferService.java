package com.example.bankrest.transfer;


import com.example.bankrest.card.Card;
import com.example.bankrest.card.CardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransferService {

    @Autowired
    private CardRepository cardRepository;

    @Transactional // если что-то упадёт в середине — вся операция откатится, деньги не потеряются
    public String transfer(TransferRequest request) {
        // берём обе карты из базы
        Card fromCard = cardRepository.findById(request.getFromCardId()).orElse(null);
        Card toCard = cardRepository.findById(request.getToCardId()).orElse(null);

        // проверяем что карты существуют
        if (fromCard == null || toCard == null) {
            return "Card not found";
        }

        // проверяем что обе карты принадлежат одному пользователю
        if (!fromCard.getUser().getId().equals(toCard.getUser().getId())) {
            return "You can only transfer between your own cards";
        }

        // проверяем что обе карты активны
        if (!fromCard.getStatus().equals("ACTIVE")) {
            return "Sender card is not active";
        }
        if (!toCard.getStatus().equals("ACTIVE")) {
            return "Receiver card is not active";
        }

        // проверяем что сумма больше 0
        if (request.getAmount() <= 0) {
            return "Amount must be greater than 0";
        }

        // проверяем что денег хватает
        if (fromCard.getBalance() < request.getAmount()) {
            return "Not enough balance";
        }

        // переводим деньги
        fromCard.setBalance(fromCard.getBalance() - request.getAmount());
        toCard.setBalance(toCard.getBalance() + request.getAmount());

        // сохраняем обе карты
        cardRepository.save(fromCard);
        cardRepository.save(toCard);

        return "Transfer successful";
    }
}