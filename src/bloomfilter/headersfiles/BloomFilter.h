#ifndef BLOOMFILTER_H
#define BLOOMFILTER_H

#include <string>
#include "IHashfunction.h"
#include "IData.h"
#include <vector>
using namespace std;

class BloomFilter {
private:
    int* m_bitArray;                   // Bit array: 0 or 1
    int m_bitSize;                     // Size of the array 
    vector<IHashfunction*> m_hashFuncs;  // vector of hash function pointers
    int m_numHashFunctions;            // number of hash functions
    IData* m_data;                     // pointer to where data store
public:
    // deafult constructor
    BloomFilter();
    // constructor: receives bit array size, array of hash functions, their count, and the data
    BloomFilter(int size, vector<IHashfunction*> hashFuncs, int numHashFuncs, IData* data);
    

    //should build a constructor that inits data for when no data is stored

    //destructor
    ~BloomFilter();

     // getters
    const int* getBitArray() const;
    int getSize() const;
    int getNumHashFunctions() const;
    int getBit(int index) const; 
    IData* getData()const;
    vector<IHashfunction*> getHashFuncs() const;

    //setters
    void setBit(int index,int value);  //set bit
    void setBloomfilterArray(int* arr, int size);
    void setData(IData* data);
    void setHashFuncs(vector<IHashfunction*> functions);
    void setBitSize(int size);
    void setnumHashFunctions(int numHashFunctions);


    // when we add url updateFilter set relevant bits
    void updateArray(const string& url);

    // checks if a url might be in the blacklist (if it fits the bloom filter array)
    bool mightContain(const string& url) const;

    // checks if a url might be in the blacklist and is actually there (true true)
    bool inList(const string& url) const;


};

#endif // BLOOMFILTER_H
