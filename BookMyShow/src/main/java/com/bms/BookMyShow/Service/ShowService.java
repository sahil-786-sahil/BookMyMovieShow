package com.bms.BookMyShow.Service;

import com.bms.BookMyShow.Entity.Movie;
import com.bms.BookMyShow.Entity.Screen;
import com.bms.BookMyShow.Entity.Show;
import com.bms.BookMyShow.Entity.ShowSeat;
import com.bms.BookMyShow.dto.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.bms.BookMyShow.repository.MovieRepository;
import com.bms.BookMyShow.Exception.ResourseNotFoundException;
import com.bms.BookMyShow.repository.ScreenRepository;
import com.bms.BookMyShow.repository.ShowRepository;
import com.bms.BookMyShow.repository.ShowSeatRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ShowService {

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private ScreenRepository screenRepository;

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private ShowSeatRepository showSeatRepository;

    public ShowDto createShow(ShowDto showDto){
        Show show=new Show();
        Movie movie= movieRepository.findById(showDto.getMovie().getId())
                .orElseThrow(()->new ResourseNotFoundException("Movie not found"));
        Screen screen= screenRepository.findById(showDto.getMovie().getId())
                .orElseThrow(()->new ResourseNotFoundException("Screen not found"));

        show.setMovie(movie);
        show.setScreen(screen);
        show.setStartTime(showDto.getStartTime());
        show.setEndTime(showDto.getEndTime());

        Show savedShow=showRepository.save(show);

        List<ShowSeat> availableseats=showSeatRepository.findByShowIdAndStatus(savedShow.getId(),"AVAILABLE");
        return maptoDto(savedShow,availableseats);
    }

    public ShowDto findById(Long id){
        Show show=showRepository.findById(id)
                .orElseThrow(()->new ResourseNotFoundException(" show not found "));
        List<ShowSeat> availableseats=showSeatRepository.findByShowIdAndStatus(show.getId(),"AVAILABLE");
        return maptoDto(show,availableseats);
    }


    public List<ShowDto> getAllShows(){
        List<Show> shows=showRepository.findAll();
        return shows.stream()
                .map(show -> {
                    List<ShowSeat> availableseats=showSeatRepository.findByShowIdAndStatus(show.getId(),"AVAILABLE");
                    return maptoDto(show,availableseats);
                })
                .collect(Collectors.toList());
    }
    public List<ShowDto> getshowsByMovie(Long movieId){
        List<Show> shows=showRepository.findByMovieId(movieId);
        return shows.stream()
                .map(show -> {
                    List<ShowSeat> availableseats=showSeatRepository.findByShowIdAndStatus(show.getId(),"AVAILABLE");
                    return maptoDto(show,availableseats);
                })
                .collect(Collectors.toList());
    }
    public List<ShowDto> getshowByMovieandCity(Long movieId,String city){
        List<Show> shows=showRepository.findByMovie_IdAndScreen_Theater_city(movieId,city);
        return shows.stream()
                .map(show -> {
                    List<ShowSeat> availableseats=showSeatRepository.findByShowIdAndStatus(show.getId(),"AVAILABLE");
                    return maptoDto(show,availableseats);
                })
                .collect(Collectors.toList());
    }
    public List<ShowDto> getshowByDateRange(LocalDateTime startTime,LocalDateTime endTime){
        List<Show> shows=showRepository.findByStartTimeBetween(startTime,endTime);
        return shows.stream()
                .map(show -> {
                    List<ShowSeat> availableseats=showSeatRepository.findByShowIdAndStatus(show.getId(),"AVAILABLE");
                    return maptoDto(show,availableseats);
                })
                .collect(Collectors.toList());
    }
    private ShowDto maptoDto(Show show,List<ShowSeat> availableSeat){

        ShowDto showDto=new ShowDto();
        showDto.setId(show.getId());
        showDto.setStartTime(show.getStartTime());
        showDto.setEndTime(show.getEndTime());
        showDto.setMovie(new MovieDto(
                show.getMovie().getId(),
                show.getMovie().getTitle(),
                show.getMovie().getDescriiption(),
                show.getMovie().getGenre(),
                show.getMovie().getLanguage(),
                show.getMovie().getDurationmins(),
                show.getMovie().getRealiseDate(),
                show.getMovie().getPosterUrl()

        ));
        TheaterDto theaterDto=new TheaterDto(
                show.getScreen().getTheater().getId(),
                show.getScreen().getTheater().getName(),
                show.getScreen().getTheater().getAdress(),
                show.getScreen().getTheater().getCity(),
                show.getScreen().getTheater().getTotalScreen()
        );

       showDto.setScreen(new ScreenDto(
               show.getScreen().getId(),
               show.getScreen().getName(),
               show.getScreen().getTotalSeats(),
               theaterDto
       ));
       List<showSeatDto> seatDtos=availableSeat.stream()
               .map(seat->{
                   showSeatDto seatdto=new showSeatDto();
                   seatdto.setId(seat.getId());
                   seatdto.setStatus(seat.getStatus());
                   seatdto.setPrice(seat.getPrice());

                   SeatDto baseseatDto=new SeatDto();
                   baseseatDto.setId(seat.getSeat().getId());
                   baseseatDto.setSeatNumber(seat.getSeat().getSeatNumber());
                   baseseatDto.setSeatType(seat.getSeat().getSeatType());
                   baseseatDto.setBasePrice(seat.getSeat().getBasePrice());
                   seatdto.setSeat(baseseatDto);
                   return seatdto;
               })
               .collect(Collectors.toList());
       showDto.setAvailableseats(seatDtos);
       return showDto;
    }
}
