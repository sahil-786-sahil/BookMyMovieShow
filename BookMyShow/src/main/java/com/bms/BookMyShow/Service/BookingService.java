package com.bms.BookMyShow.Service;

import com.bms.BookMyShow.Entity.*;
import com.bms.BookMyShow.dto.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.bms.BookMyShow.repository.BookingRepository;
import com.bms.BookMyShow.repository.ShowRepository;
import com.bms.BookMyShow.repository.ShowSeatRepository;
import com.bms.BookMyShow.repository.UserRepository;
import com.bms.BookMyShow.Exception.ResourseNotFoundException;
import com.bms.BookMyShow.Exception.SeatUnavailableException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BookingService {


    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private ShowSeatRepository showSeatRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Transactional
    public Bookingdto createBooking(BookingRequestDto bookingRequestDto){
        User user= userRepository.findById(bookingRequestDto.getUserId())
                .orElseThrow(()->new ResourseNotFoundException("User not found"));
        Show show =showRepository.findById(bookingRequestDto.getShowId())
                .orElseThrow(()->new ResourseNotFoundException("show not found"));
        List<ShowSeat> selectedSeat=showSeatRepository.findAllById(bookingRequestDto.getSeatIds());

        for(ShowSeat seat:selectedSeat){
            if(!"AVAILABLE".equals(seat.getStatus())){
                throw  new SeatUnavailableException("Seat"+seat.getSeat().getSeatNumber()+"is not available");
            }
            seat.setStatus("LOCKED");
        }
        showSeatRepository.saveAll(selectedSeat);
        Double totalamount=selectedSeat.stream().mapToDouble(ShowSeat::getPrice).sum();
        Payment payment=new Payment();
        payment.setAmount(totalamount);
        payment.setPaymentTime(LocalDateTime.now());
        payment.setPaymentMethod(bookingRequestDto.getPaymentMethod());
        payment.setStatus("SUCCESS");
        payment.setTransaction_Id(UUID.randomUUID().toString());

        Booking booking=new Booking();
        booking.setShow(show);
        booking.setStatus("CONFIRMED");
        booking.setTotalAmount(totalamount);
        booking.setUser(user);
        booking.setBookingNumber(UUID.randomUUID().toString());
        booking.setBookingTime(LocalDateTime.now());
        booking.setPayment(payment);

        Booking savebooking=bookingRepository.save(booking);
        selectedSeat.forEach(seat-> {
                    seat.setStatus("BOOKED");
                    seat.setBooking(savebooking);
                }
        );
        showSeatRepository.saveAll(selectedSeat);
        return mapToBookingDto(savebooking,selectedSeat);
    }
    public Bookingdto getBookingbyId(Long Id){
        Booking booking=bookingRepository.findById(Id)
                .orElseThrow(()->new ResourseNotFoundException("Booking not found"));
        List<ShowSeat> seats=showSeatRepository.findAll()
                .stream().
                filter(seat->seat.getBooking()!=null && seat.getBooking().getId().equals(booking.getId()))
                .collect(Collectors.toList());
        return mapToBookingDto(booking,seats);

    }

    public Bookingdto getBookingbyNumber(String number){
        Booking booking=bookingRepository.findByBookingNumber(number)
                .orElseThrow(()->new ResourseNotFoundException("Booking not found"));
        List<ShowSeat> seats=showSeatRepository.findAll()
                .stream().
                filter(seat->seat.getBooking()!=null && seat.getBooking().getId().equals(booking.getId()))
                .collect(Collectors.toList());
        return mapToBookingDto(booking,seats);

    }
    @Transactional
    public Bookingdto BookingCancel(Long Id){
        Booking booking=bookingRepository.findById(Id)
                .orElseThrow(()->new ResourseNotFoundException("Booking not found"));
        booking.setStatus("CANCELLED");
        List<ShowSeat> seats=showSeatRepository.findAll()
                .stream().
                filter(seat->seat.getBooking()!=null && seat.getBooking().getId().equals(booking.getId()))
                .collect(Collectors.toList());
        seats.forEach(seat->{
                seat.setStatus("Available");
                seat.setBooking(null);
        });

        if(booking.getPayment()!=null){
            booking.getPayment().setStatus(null);
        }
        Booking updateBooking=bookingRepository.save(booking);
        showSeatRepository.saveAll(seats);
        return mapToBookingDto(updateBooking,seats);
    }
    public List<Bookingdto> getBookingbyuserId(Long userId){
        List<Booking> bookings=bookingRepository.findByUserId(userId);
        return bookings.stream()
                .map(booking->{
                    List<ShowSeat> seats=showSeatRepository.findAll().stream()
                            .filter(seat->seat.getBooking()!=null && seat.getBooking().getId().equals(booking.getId()))
                            .collect(Collectors.toList());
                    return mapToBookingDto(booking,seats);
                })
                .collect(Collectors.toList());

    }
    private Bookingdto mapToBookingDto(Booking booking,List<ShowSeat> seats){
        Bookingdto bookingdto=new Bookingdto();
        booking.setId(booking.getId());
        booking.setBookingNumber(booking.getBookingNumber());
        booking.setBookingTime(booking.getBookingTime());
        booking.setStatus(booking.getStatus());
        booking.setTotalAmount(booking.getTotalAmount());

        UserDto userDto=new UserDto();
        userDto.setId(booking.getUser().getId());
        userDto.setName(booking.getUser().getName());
        userDto.setEmail(booking.getUser().getEmail());
        userDto.setEmail(booking.getUser().getPhoneNumber());
        bookingdto.setUser(userDto);

        ShowDto showDto=new ShowDto();
        showDto.setId(booking.getShow().getId());
        showDto.setStartTime(booking.getShow().getStartTime());
        showDto.setEndTime(booking.getShow().getEndTime());

        MovieDto movieDto=new MovieDto();
        movieDto.setId(booking.getShow().getMovie().getId());
        movieDto.setTitle(booking.getShow().getMovie().getTitle());
        movieDto.setDescriiption(booking.getShow().getMovie().getDescriiption());
        movieDto.setGenre(booking.getShow().getMovie().getGenre());
        movieDto.setLanguage(booking.getShow().getMovie().getLanguage());
        movieDto.setDurationmins(booking.getShow().getMovie().getDurationmins());
        movieDto.setRealiseDate(booking.getShow().getMovie().getRealiseDate());
        movieDto.setPosterUrl(booking.getShow().getMovie().getPosterUrl());
        showDto.setMovie(movieDto);

        ScreenDto screenDto=new ScreenDto();
        screenDto.setId(booking.getShow().getScreen().getId());
        screenDto.setName(booking.getShow().getScreen().getName());
        screenDto.setTotalSeats(booking.getShow().getScreen().getTotalSeats());

        TheaterDto theaterDto=new TheaterDto();
        theaterDto.setId(booking.getShow().getScreen().getTheater().getId());
        theaterDto.setName(booking.getShow().getScreen().getTheater().getName());
        theaterDto.setAdress(booking.getShow().getScreen().getTheater().getAdress());
        theaterDto.setCity(booking.getShow().getScreen().getTheater().getCity());
        theaterDto.setTotalScreen(booking.getShow().getScreen().getTheater().getTotalScreen());

        screenDto.setTheater(theaterDto);
        showDto.setScreen(screenDto);
        bookingdto.setShow(showDto);

        List<showSeatDto> showdtos=seats.stream()
                .map(seat->{
                     showSeatDto seatDto=new showSeatDto();
                     seatDto.setId(seat.getId());
                     seatDto.setStatus(seat.getStatus());
                     seatDto.setPrice(seat.getPrice());

                     SeatDto baseSeat=new SeatDto();
                     baseSeat.setId(seat.getSeat().getId());
                     baseSeat.setSeatNumber(seat.getSeat().getSeatNumber());
                     baseSeat.setBasePrice(seat.getSeat().getBasePrice());
                    baseSeat.setSeatType(seat.getSeat().getSeatType());
                    seatDto.setSeat(baseSeat);
                    return seatDto;
                        })
                .collect(Collectors.toList());
        bookingdto.setSeats(showdtos);

        if(booking.getPayment()!=null){
          PaymentDto paymentDto=new PaymentDto();
          paymentDto.setId(booking.getPayment().getId());
            paymentDto.setStatus(booking.getPayment().getStatus());
            paymentDto.setPaymentTime(booking.getPayment().getPaymentTime());
            paymentDto.setAmount(booking.getPayment().getAmount());
            paymentDto.setPaymentMethod(booking.getPayment().getPaymentMethod());
            paymentDto.setTransaction_Id(booking.getPayment().getTransaction_Id());
            bookingdto.setPayment(paymentDto);
        }
        return bookingdto;
    }
}
