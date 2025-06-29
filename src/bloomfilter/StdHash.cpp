#include "StdHash.h"
#include <string>
#include <functional>
#include <cstring>
#include <stdexcept>
#include <iostream>

using namespace std;

    // Constructor: can optionally repeat hashing internally
    StdHash :: StdHash(int repeatCount)
    :m_repeat(repeatCount){
        
    } // 1 = std::hash once, 2 = std::hash twice...

    // Applies hashing (once or multiple times depending on repeatCount)
    size_t StdHash::hash(const std::string& data) const {
        std::hash<std::string> hasher;
    
        size_t result = hasher(data);  
    
        for (int i = 1; i < m_repeat; i++) {
            result = hasher(std::to_string(result));
        }
    
        return result;
    }
    
    
    
    