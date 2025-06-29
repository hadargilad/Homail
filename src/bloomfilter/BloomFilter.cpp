#include "BloomFilter.h"
#include <string>
#include <cstring>
#include <stdexcept>
#include <vector>

using namespace std;

// Deafult constructor
BloomFilter::BloomFilter()
    : m_bitSize(1000),  // default size
      m_numHashFunctions(0),
      m_data(nullptr) {
    // Initialize an empty bit array of default size
    m_bitArray = new int[m_bitSize];

    // Initialize all bits to 0
    std::memset(m_bitArray, 0, m_bitSize * sizeof(int));
}

//Constructor: receives bit array size, array of hash functions, their count, and the data
BloomFilter :: BloomFilter(int size, vector<IHashfunction*> hashFuncs, int numHashFuncs, IData* data)
//Initializer list
    : m_bitSize(size),
    m_hashFuncs(std::move(hashFuncs)),
    m_numHashFunctions(numHashFuncs),
    m_data(data)
{
    //creating bit array
    m_bitArray = new int[m_bitSize];

    //initializing all bits to 0
    std::memset(m_bitArray, 0, m_bitSize * sizeof(int));

    //trying to load array from data file
    m_data->loadBitArray(m_bitArray, m_bitSize);
}

//destructor
BloomFilter::~BloomFilter() {

    delete[] m_bitArray;
}

// getters
const int* BloomFilter :: getBitArray() const{
    return m_bitArray;
}

int BloomFilter :: getSize() const{
    return m_bitSize;
    
}
int BloomFilter :: getNumHashFunctions() const{
    return m_numHashFunctions;
    
}
int BloomFilter :: getBit(int index) const{
    return m_bitArray[index];
    
}
IData* BloomFilter :: getData()const{
    return m_data;
    
}
vector<IHashfunction*> BloomFilter::getHashFuncs() const { 
    return m_hashFuncs;
}

//setters
void BloomFilter :: setBit(int index,int value){ //set bit
    if ((index >= 0) && (index < m_bitSize)) {
        m_bitArray[index] = value;
    }
    else {
        throw std::out_of_range("BloomFilter: index is out of bounds\n");
    }

} 
void BloomFilter :: setBloomfilterArray(int* arr, int size){
    delete[] m_bitArray;
    m_bitArray = arr;
    m_bitSize = size;
    
}
void BloomFilter :: setData(IData* data){
    m_data = data;
    
}
void BloomFilter::setHashFuncs(vector<IHashfunction*> functions) {  
    m_hashFuncs = functions;
    m_numHashFunctions = functions.size(); 
}

void BloomFilter :: setBitSize(int size){
    m_bitSize = size;
}
void BloomFilter :: setnumHashFunctions(int numHashFunctions){
    m_numHashFunctions = numHashFunctions;
}

// when we add url updateFilter set relevant bits
void BloomFilter::updateArray(const string& url) {
    for (const auto& hashFunc : m_hashFuncs) { 
        size_t hashValue = hashFunc->hash(url);    
        int index = hashValue % m_bitSize;
        setBit(index, 1);
    }
    m_data->saveBitArray(m_bitArray, m_bitSize);
}


// checks if a url might be in the blacklist (if it fits the bloom filter array)
bool BloomFilter::mightContain(const string& url) const {
    for (const auto& hashFunc : m_hashFuncs) {
        // hashing url
        size_t hashValue = hashFunc->hash(url);
        // retrieve array index according to hash result
        int index = hashValue % m_bitSize;
        // if any bit is 0 then the URL is definitely not blacklisted
        if (getBit(index) == 0) {
            return false;
        }
    }
    return true;
}


//check if URL is really in blacklist
bool BloomFilter :: inList(const string& url) const{
    if(!mightContain(url)) {
        return false;
    }
    return m_data->urlExists(url);
    
}

