package com.ak.FB.service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;

import org.springframework.stereotype.Service;

import com.ak.FB.helpers.ThreadManager;
import com.ak.FB.model.Bookings;
import com.ak.FB.model.Cities;
import com.ak.FB.model.Flight;
import com.ak.FB.model.Member;
import com.ak.FB.model.Traveler;
import com.ak.FB.repository.BookingRepository;
import com.ak.FB.repository.CitiesRepository;
import com.ak.FB.repository.FlightRepository;
import com.ak.FB.repository.MemberRepository;
import com.ak.FB.repository.TravelerRepository;


@Service
public class FlightManager {

    private FlightRepository fRepository;
    private CitiesRepository cRepository;
    private MemberRepository mRepository;
    private TravelerRepository tRepository;
    private BookingRepository bRepository;

    public FlightManager(FlightRepository fr, CitiesRepository cr, MemberRepository mr, TravelerRepository tr, BookingRepository br){
        this.fRepository = fr;
        this.cRepository = cr;
        this.mRepository = mr;
        this.tRepository = tr;
        this.bRepository = br;
    }

    public Map<String,Object> lookForFlight(String from, String to,Map<Object,Object> data){

        Callable<Map<String,Object>> lookFlights = () -> {
            Map<String,Object> returnObject = new HashMap<>();
            List<Flight> returnFListObject = null;

            Map<String,Cities> flightData = extractCitys(from,to,data);

            returnFListObject = fRepository.findFlights(LocalDate.parse(data.get("start").toString()),flightData.get("from").getId(),flightData.get("to").getId());
            returnObject.put("available", returnFListObject);
        
            return returnObject;
        };

        Map<String,Object> resultRef = null;
        Future<Map<String,Object>> result = ThreadManager.executeThread(resultRef,lookFlights);
        try{
            if(result.isDone()){
                resultRef = result.get();
                return  resultRef;
            }
        }catch (Exception e){
            System.out.println(e.getMessage());
        }

        return null;
    }

    private Map<String,Cities> extractCitys(String from, String to, Map<Object,Object> data){

        Map<String,Cities> cityData = new HashMap<>();

        List<Cities> availableCities = cRepository.findCities(from, to);

        if(availableCities.get(0).getName().equals(from)){
            cityData.put("from", availableCities.get(0));
            cityData.put("to", availableCities.get(1));
        }else{
            cityData.put("to", availableCities.get(0));
            cityData.put("from", availableCities.get(1));
        }

        return cityData;
    }


    public Integer bookTheFlight(String email,Map<Object,Object> data){


        Map<String,Object> memberExist_Check = memberExist(email);
        if((Boolean) memberExist_Check.get("exist") == false){
            return 1;
        }

        Map<String,Object> flightExist_Check = flightExist(Long.parseLong(data.get("flight_id").toString()));
        if((Boolean) flightExist_Check.get("exist") == false){
            return 2;
        }

        Traveler t = extractTraveler_data(data);
        Member mem = (Member) memberExist_Check.get("type");
        System.out.println(mem);
        t.setMember_id(mem.getId());
        t.setCreated(LocalDate.now());

        tRepository.save(t);
        
        t = mineTravelerData_db(t);

        Bookings bookObj = createBooking_Obj(flightExist_Check,t);
        bRepository.save(bookObj);
        return 200;

    }

    private Bookings createBooking_Obj(Map<String,Object> flightExist_Check, Traveler t) {
        Bookings b = new Bookings();
        b.setMember_id(t.getMember_id().intValue());
        b.setTraveler_id(t.getId().intValue());

        Flight flight =(Flight) flightExist_Check.get("type");
        b.setFlight_id(flight.getId().intValue());
        b.setTicketno(UUID.randomUUID().toString().split("-")[0]);
        b.setSeatno(String.valueOf(Math.round(Math.random())));
        b.setDate(flight.getDeparture_date());
        b.setTime(flight.getDeparture_time());
        b.setPrice(flight.getPrice());
        b.setFrom_city_id(flight.getFrom_city_id());
        b.setTo_city_id(flight.getTo_city_id());

        return b;
        
    }

    private Traveler mineTravelerData_db(Traveler t) {
        
        return tRepository.findByEmailAndMemberId(t.getEmail(),t.getMember_id());
    }

    private Traveler extractTraveler_data(Map<Object,Object> data){

        Traveler trav = new Traveler();
        trav.setFirst_name(data.get("passenger_name").toString());
        trav.setSurname(data.get("passenger_surname").toString());
        trav.setAge(Integer.parseInt(data.get("passenger_age").toString()));
        trav.setGender(data.get("passenger_gender").toString());
        trav.setEmail(data.get("passenger_email").toString());

        return trav;
    }

    private Map<String,Object> flightExist(long flightId){

        Optional<Flight> flight = fRepository.findById(flightId);

        Flight exist = null;
        Map<String,Object> returnObj = new HashMap<>();

        if (flight.isPresent()) {
            exist = flight.get();
        }

        if(exist != null){
            returnObj.put("exist", true);
            returnObj.put("type", exist);
            return returnObj;
        }else{
            returnObj.put("exist", false);
            returnObj.put("type", null);
            return returnObj;
        }

    }

    private Map<String,Object> memberExist(String email){

        Member mem = mRepository.findByEmail(email);
        Map<String,Object> returnObj = new HashMap<>();
        
        if(mem != null){
            returnObj.put("exist", true);
            returnObj.put("type", mem);
            return returnObj;
        }else{
            returnObj.put("exist", false);
            returnObj.put("type", null);
            return returnObj;
        }
    }
}
